package com.example.demo.service.serviceimpl;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.example.demo.provider.PushNotificationProvider;
import com.example.demo.service.EmergencyNotificationService;
import com.example.demo.util.DistanceCalculator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EmergencyNotificationServiceImpl implements EmergencyNotificationService {
    private static final Logger log = LoggerFactory.getLogger(EmergencyNotificationServiceImpl.class);

    private final EmergencyRepository emergencyRepository;
    private final AiAnalysisRepository aiAnalysisRepository;
    private final UserRepository userRepository;
    private final EmergencyContactRepository emergencyContactRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final AuthorityRepository authorityRepository;
    private final NotificationRepository notificationRepository;
    private final PushNotificationProvider pushNotificationProvider;
    private final ObjectMapper objectMapper;

    @Value("${nearby.search.radius-km:10}")
    private double defaultRadiusKm;

    @Value("${notification.retry.max-attempts:2}")
    private int retryMaxAttempts;

    @Value("${notification.retry.delay-ms:1000}")
    private int retryDelayMs;

    public EmergencyNotificationServiceImpl(
            EmergencyRepository emergencyRepository,
            AiAnalysisRepository aiAnalysisRepository,
            UserRepository userRepository,
            EmergencyContactRepository emergencyContactRepository,
            DeviceTokenRepository deviceTokenRepository,
            AuthorityRepository authorityRepository,
            NotificationRepository notificationRepository,
            PushNotificationProvider pushNotificationProvider,
            ObjectMapper objectMapper) {
        this.emergencyRepository = emergencyRepository;
        this.aiAnalysisRepository = aiAnalysisRepository;
        this.userRepository = userRepository;
        this.emergencyContactRepository = emergencyContactRepository;
        this.deviceTokenRepository = deviceTokenRepository;
        this.authorityRepository = authorityRepository;
        this.notificationRepository = notificationRepository;
        this.pushNotificationProvider = pushNotificationProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public EmergencyNotificationSendResponse sendEmergencyNotifications(String userEmail, Long emergencyId) {
        log.info("Starting notification dispatch for emergency ID: {}, triggered by: {}", emergencyId, userEmail);

        // 1. Load & Validate User
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userEmail));

        // 2. Load & Validate Emergency (with obfuscation check)
        Emergency emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new EntityNotFoundException("Emergency not found with ID: " + emergencyId));

        if (!emergency.getUser().getId().equals(currentUser.getId())) {
            throw new EntityNotFoundException("Emergency not found with ID: " + emergencyId);
        }

        // 3. Load & Validate AI Analysis
        AiAnalysis analysis = aiAnalysisRepository.findTopByEmergencyIdOrderByAnalyzedAtDesc(emergencyId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "AI analysis must be completed before sending notifications"));

        // 4. Validate Location
        if (emergency.getLatitude() == null || emergency.getLongitude() == null) {
            throw new IllegalArgumentException("Emergency location is missing");
        }

        // --- IDEMPOTENCY / DUPLICATE SEND GUARD ---
        // Prevent sending duplicate notifications with the exact same severity for this
        // emergency in the last 1 minute.
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(1);
        List<Notification> recentNotifications = notificationRepository.findAll().stream()
                .filter(n -> n.getEmergency() != null && n.getEmergency().getId().equals(emergencyId))
                .filter(n -> n.getCreatedAt() != null && n.getCreatedAt().isAfter(cutoff))
                .filter(n -> n.getDeliveryStatus() != null && n.getDeliveryStatus().equals("SENT"))
                .toList();

        // Check if there's a recent notification matching the current severity string
        boolean isDuplicate = recentNotifications.stream()
                .anyMatch(
                        n -> n.getMessage() != null && n.getMessage().contains("Severity: " + analysis.getSeverity()));

        if (isDuplicate) {
            log.info("Duplicate notification send prevented within 1-minute window for safety. Severity: {}",
                    analysis.getSeverity());
            // Map recent items to recipient results to return response summary
            List<EmergencyNotificationRecipientResult> results = recentNotifications.stream()
                    .map(n -> EmergencyNotificationRecipientResult.builder()
                            .recipientType(
                                    n.getRecipientUser() != null ? n.getRecipientUser().getRole() : "EMERGENCY_CONTACT")
                            .recipientId(n.getRecipientUser() != null ? n.getRecipientUser().getId() : null)
                            .recipientName(
                                    n.getRecipientUser() != null ? n.getRecipientUser().getFullName() : "Contact")
                            .channel("PUSH")
                            .status("SENT")
                            .build())
                    .toList();

            return EmergencyNotificationSendResponse.builder()
                    .emergencyId(emergencyId)
                    .batchId("duplicate-prevented")
                    .status("COMPLETED")
                    .totalRecipients(results.size())
                    .sent(results.size())
                    .failed(0)
                    .pushUnavailable(0)
                    .results(results)
                    .build();
        }

        String batchId = "batch-" + UUID.randomUUID().toString().substring(0, 8);

        // 5. Build Alert Payload
        String deepLink = "/emergencies/" + emergency.getId();
        String vehicleNo = (emergency.getVehicle() != null) ? emergency.getVehicle().getVehicleNumber() : null;

        EmergencyAlertPayload alertPayload = EmergencyAlertPayload.builder()
                .emergencyId(emergency.getId())
                .incidentTypes(analysis.getIncidentTypes())
                .severity(analysis.getSeverity())
                .severityScore(analysis.getSeverityScore())
                .aiSummary(analysis.getAiSummary())
                .recommendedServices(analysis.getRecommendedServices())
                .latitude(emergency.getLatitude())
                .longitude(emergency.getLongitude())
                .formattedAddress(emergency.getFormattedAddress())
                .vehicleNumber(vehicleNo)
                .createdAt(LocalDateTime.now())
                .deepLink(deepLink)
                .build();

        // 6. Resolve Recipients & Send Push Notifications
        List<EmergencyNotificationRecipientResult> recipientResults = new ArrayList<>();

        // Group active device tokens by User to deduplicate and prevent duplicate
        // alerts
        Map<User, List<DeviceToken>> userTokensMap = new LinkedHashMap<>();

        // --- Recipient Category A: User's Family Contacts ---
        List<EmergencyContact> familyContacts = emergencyContactRepository.findByUserAndActiveTrue(currentUser);
        int pushUnavailableCount = 0;

        for (EmergencyContact contact : familyContacts) {
            Optional<User> recipientUserOpt = userRepository.findByPhone(contact.getPhone());
            if (recipientUserOpt.isPresent()) {
                User recipientUser = recipientUserOpt.get();
                List<DeviceToken> activeTokens = deviceTokenRepository.findByUserAndActiveTrue(recipientUser);
                if (!activeTokens.isEmpty()) {
                    userTokensMap.put(recipientUser, activeTokens);
                } else {
                    pushUnavailableCount++;
                    recipientResults.add(EmergencyNotificationRecipientResult.builder()
                            .recipientType("EMERGENCY_CONTACT")
                            .recipientId(contact.getId())
                            .recipientName(contact.getName())
                            .channel("PUSH")
                            .status("PUSH_UNAVAILABLE")
                            .errorMessage("No active device tokens found for registered contact user account.")
                            .build());
                }
            } else {
                pushUnavailableCount++;
                recipientResults.add(EmergencyNotificationRecipientResult.builder()
                        .recipientType("EMERGENCY_CONTACT")
                        .recipientId(contact.getId())
                        .recipientName(contact.getName())
                        .channel("PUSH")
                        .status("PUSH_UNAVAILABLE")
                        .errorMessage("No registered app user account found for contact phone number.")
                        .build());
            }
        }

        // --- Recipient Category B: Registered Nearby DB Authorities ---
        List<String> requiredServices = fromJsonList(analysis.getRecommendedServices());
        List<Authority> dbAuthorities = authorityRepository.findAll().stream()
                .filter(auth -> auth.getActive() != null && auth.getActive())
                .filter(auth -> auth.getLatitude() != null && auth.getLongitude() != null)
                .toList();

        for (Authority auth : dbAuthorities) {
            // Check if matches required types
            boolean matchesRequiredType = requiredServices.stream()
                    .anyMatch(reqType -> matchesAuthorityType(reqType, auth.getAuthorityType()));

            if (matchesRequiredType) {
                double dist = DistanceCalculator.calculateDistance(
                        emergency.getLatitude(), emergency.getLongitude(),
                        auth.getLatitude(), auth.getLongitude());

                if (dist <= defaultRadiusKm) {
                    // Look up registered authority user account via email
                    if (auth.getEmail() != null && !auth.getEmail().trim().isEmpty()) {
                        Optional<User> authUserOpt = userRepository.findByEmail(auth.getEmail().trim());
                        if (authUserOpt.isPresent() && "AUTHORITY".equals(authUserOpt.get().getRole())) {
                            User authUser = authUserOpt.get();
                            List<DeviceToken> tokens = deviceTokenRepository.findByUserAndActiveTrue(authUser);
                            if (!tokens.isEmpty()) {
                                userTokensMap.put(authUser, tokens);
                            } else {
                                recipientResults.add(EmergencyNotificationRecipientResult.builder()
                                        .recipientType("AUTHORITY")
                                        .recipientId(auth.getId())
                                        .recipientName(auth.getName())
                                        .channel("PUSH")
                                        .status("PUSH_UNAVAILABLE")
                                        .errorMessage("Authority has no active device tokens.")
                                        .build());
                            }
                        } else {
                            // Unregistered database authority email/account
                            recipientResults.add(EmergencyNotificationRecipientResult.builder()
                                    .recipientType("AUTHORITY")
                                    .recipientId(auth.getId())
                                    .recipientName(auth.getName())
                                    .channel("PUSH")
                                    .status("PUSH_UNAVAILABLE")
                                    .errorMessage("No registered AUTHORITY user matching database authority email.")
                                    .build());
                        }
                    } else {
                        recipientResults.add(EmergencyNotificationRecipientResult.builder()
                                .recipientType("AUTHORITY")
                                .recipientId(auth.getId())
                                .recipientName(auth.getName())
                                .channel("PUSH")
                                .status("PUSH_UNAVAILABLE")
                                .errorMessage("No contact email listed to lookup registered authority account.")
                                .build());
                    }
                }
            }
        }

        // 7. Dispatching and Persisting Notifications
        int sentNotifications = 0;
        int failedNotifications = 0;

        if (userTokensMap.isEmpty() && pushUnavailableCount == 0 && recipientResults.isEmpty()) {
            return EmergencyNotificationSendResponse.builder()
                    .emergencyId(emergencyId)
                    .batchId(batchId)
                    .status("NO_PUSH_RECIPIENTS")
                    .totalRecipients(0)
                    .sent(0)
                    .failed(0)
                    .pushUnavailable(0)
                    .results(Collections.emptyList())
                    .build();
        }

        if (userTokensMap.isEmpty()) {
            return EmergencyNotificationSendResponse.builder()
                    .emergencyId(emergencyId)
                    .batchId(batchId)
                    .status("NO_PUSH_RECIPIENTS")
                    .totalRecipients(recipientResults.size())
                    .sent(0)
                    .failed(0)
                    .pushUnavailable(pushUnavailableCount)
                    .results(recipientResults)
                    .build();
        }

        // Prepare FCM Payload Maps
        String title = "CRITICAL ROAD EMERGENCY";
        String messageBody = String.format("A road accident requiring response is reported near %s. Severity: %s.",
                emergency.getFormattedAddress() != null ? emergency.getFormattedAddress() : "your location",
                analysis.getSeverity());

        Map<String, String> dataPayload = new LinkedHashMap<>();
        dataPayload.put("emergencyId", String.valueOf(emergency.getId()));
        dataPayload.put("severity", analysis.getSeverity());
        dataPayload.put("latitude", String.valueOf(emergency.getLatitude()));
        dataPayload.put("longitude", String.valueOf(emergency.getLongitude()));
        dataPayload.put("screen", "EMERGENCY_DETAILS");

        for (Map.Entry<User, List<DeviceToken>> entry : userTokensMap.entrySet()) {
            User recipient = entry.getKey();
            List<DeviceToken> tokens = entry.getValue();

            // Set FCM notification priority based on Severity
            String pushPriority = "normal";
            if ("CRITICAL".equalsIgnoreCase(analysis.getSeverity())
                    || "HIGH".equalsIgnoreCase(analysis.getSeverity())) {
                pushPriority = "high";
            }
            dataPayload.put("priority", pushPriority);

            boolean recipientSuccess = false;
            String errorMessage = null;

            for (DeviceToken token : tokens) {
                // Instantly create a PENDING record in DB
                Notification record = Notification.builder()
                        .emergency(emergency)
                        .recipientUser(recipient)
                        .notificationType("PUSH")
                        .title(title)
                        .message(messageBody)
                        .deliveryStatus("PENDING")
                        .build();
                record = notificationRepository.save(record);

                // Run Push Send with transient retry logic
                PushSendResult sendResult = sendWithRetry(token, title, messageBody, dataPayload);

                if (sendResult.isSuccess()) {
                    record.setDeliveryStatus("SENT");
                    record.setSentAt(LocalDateTime.now());
                    notificationRepository.save(record);
                    recipientSuccess = true;
                } else {
                    record.setDeliveryStatus("FAILED");
                    notificationRepository.save(record);
                    errorMessage = sendResult.getErrorMessage();

                    // If error is registering token invalid (expired / unregistered), deactivate
                    // token
                    if (isInvalidTokenError(sendResult.getErrorCode())) {
                        token.setActive(false);
                        deviceTokenRepository.save(token);
                        log.info("Deactivating invalid FCM token: {}", token.getToken());
                    }
                }
            }

            if (recipientSuccess) {
                sentNotifications++;
                recipientResults.add(EmergencyNotificationRecipientResult.builder()
                        .recipientType(recipient.getRole())
                        .recipientId(recipient.getId())
                        .recipientName(recipient.getFullName())
                        .channel("PUSH")
                        .status("SENT")
                        .build());
            } else {
                failedNotifications++;
                recipientResults.add(EmergencyNotificationRecipientResult.builder()
                        .recipientType(recipient.getRole())
                        .recipientId(recipient.getId())
                        .recipientName(recipient.getFullName())
                        .channel("PUSH")
                        .status("FAILED")
                        .errorMessage(errorMessage)
                        .build());
            }
        }

        String overallStatus = (failedNotifications == 0) ? "COMPLETED"
                : (sentNotifications > 0 ? "PARTIAL" : "FAILED");

        return EmergencyNotificationSendResponse.builder()
                .emergencyId(emergencyId)
                .batchId(batchId)
                .status(overallStatus)
                .totalRecipients(recipientResults.size())
                .sent(sentNotifications)
                .failed(failedNotifications)
                .pushUnavailable(pushUnavailableCount)
                .results(recipientResults)
                .build();
    }

    @Override
    public List<Notification> getNotificationsByEmergency(String userEmail, Long emergencyId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userEmail));
        Emergency emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new EntityNotFoundException("Emergency not found: " + emergencyId));

        // Ownership/Role security: User owns emergency, or User is a recipient of a
        // notification in it, or is Admin/Authority
        boolean isOwner = emergency.getUser().getId().equals(user.getId());
        boolean isAuthOrAdmin = "ADMIN".equals(user.getRole()) || "AUTHORITY".equals(user.getRole());

        if (!isOwner && !isAuthOrAdmin) {
            throw new SecurityException("Access denied to notifications for this emergency");
        }

        return notificationRepository.findAll().stream()
                .filter(n -> n.getEmergency() != null && n.getEmergency().getId().equals(emergencyId))
                .filter(n -> isOwner || isAuthOrAdmin
                        || (n.getRecipientUser() != null && n.getRecipientUser().getId().equals(user.getId())))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Notification markAsRead(String userEmail, Long notificationId) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found: " + notificationId));

        if (notification.getRecipientUser() == null || !notification.getRecipientUser().getId().equals(user.getId())) {
            throw new SecurityException("Not authorized to read someone else's notification");
        }

        notification.setDeliveryStatus("READ");
        notification.setReadAt(LocalDateTime.now());
        if (notification.getDeliveredAt() == null) {
            notification.setDeliveredAt(LocalDateTime.now());
        }
        return notificationRepository.save(notification);
    }

    private PushSendResult sendWithRetry(DeviceToken token, String title, String body, Map<String, String> data) {
        int attempts = 0;
        PushSendResult result = null;
        while (attempts < retryMaxAttempts) {
            attempts++;
            result = pushNotificationProvider.send(token.getToken(), title, body, data);
            if (result.isSuccess() || !isTransientError(result.getErrorCode())) {
                break;
            }
            if (attempts < retryMaxAttempts) {
                log.info("Transient error detected. Retrying push send (attempt {}/{})", attempts + 1,
                        retryMaxAttempts);
                try {
                    Thread.sleep(retryDelayMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        return result;
    }

    private boolean isTransientError(String errorCode) {
        if (errorCode == null)
            return false;
        String code = errorCode.toUpperCase();
        return code.contains("UNAVAILABLE") || code.contains("INTERNAL") || code.contains("TIMEOUT");
    }

    private boolean isInvalidTokenError(String errorCode) {
        if (errorCode == null)
            return false;
        String code = errorCode.toUpperCase();
        return code.contains("INVALID") || code.contains("UNREGISTERED") || code.contains("BAD_REGISTRATION");
    }

    private boolean matchesAuthorityType(String requiredService, String authorityType) {
        if (requiredService == null || authorityType == null)
            return false;
        String r = requiredService.toUpperCase();
        String a = authorityType.toUpperCase();
        switch (r) {
            case "POLICE":
                return a.equalsIgnoreCase("POLICE");
            case "AMBULANCE":
                return a.equalsIgnoreCase("AMBULANCE");
            case "HOSPITAL":
                return a.equalsIgnoreCase("HOSPITAL");
            case "FIRE_RESCUE":
                return a.equalsIgnoreCase("FIRE") || a.equalsIgnoreCase("RESCUE_TEAM");
            case "ROADSIDE_ASSISTANCE":
                return a.equalsIgnoreCase("MECHANIC");
            default:
                return false;
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> fromJsonList(String json) {
        if (json == null || json.isBlank())
            return List.of();
        try {
            return objectMapper.readValue(json, List.class);
        } catch (JsonProcessingException e) {
            return Arrays.asList(json.split(","));
        }
    }
}
