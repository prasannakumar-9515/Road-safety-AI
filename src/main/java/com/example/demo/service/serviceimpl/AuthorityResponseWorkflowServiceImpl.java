package com.example.demo.service.serviceimpl;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.example.demo.service.AuthorityResponseWorkflowService;
import com.example.demo.service.ResponseStatusTransitionService;
import com.example.demo.provider.PushNotificationProvider;
import com.example.demo.event.RescueResponseUpdatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorityResponseWorkflowServiceImpl implements AuthorityResponseWorkflowService {

    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final EmergencyRepository emergencyRepository;
    private final IncidentAuthorityRepository incidentAuthorityRepository;
    private final RescueResponseRepository rescueResponseRepository;
    private final AiAnalysisRepository aiAnalysisRepository;
    private final NotificationRepository notificationRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final AuditLogRepository auditLogRepository;
    private final ResponseStatusTransitionService statusTransitionService;
    private final PushNotificationProvider pushNotificationProvider;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private Authority validateAuthorityUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new SecurityException("User not found: " + email));
        if (!"AUTHORITY".equalsIgnoreCase(user.getRole())) {
            throw new SecurityException("Access denied. User does not have AUTHORITY role.");
        }
        return authorityRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Authority profile not found for email: " + email));
    }

    private List<String> parseJsonList(String json) {
        if (json == null || json.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (Exception e) {
            log.warn("Failed to parse recommended services JSON: {}", json, e);
            return Collections.emptyList();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuthorityEmergencySummaryResponse> getInbox(String userEmail) {
        Authority authority = validateAuthorityUser(userEmail);
        List<IncidentAuthority> list = incidentAuthorityRepository.findByAuthorityId(authority.getId());

        return list.stream().map(ia -> {
            Emergency emergency = ia.getEmergency();
            AiAnalysis analysis = aiAnalysisRepository.findTopByEmergencyIdOrderByAnalyzedAtDesc(emergency.getId())
                    .orElse(null);

            return AuthorityEmergencySummaryResponse.builder()
                    .emergencyId(emergency.getId())
                    .emergencyType(emergency.getEmergencyType())
                    .severity(analysis != null ? analysis.getSeverity() : "UNKNOWN")
                    .address(emergency.getFormattedAddress())
                    .recommendedServices(analysis != null ? analysis.getRecommendedServices() : null)
                    .notifiedAt(ia.getCreatedAt())
                    .responseStatus(ia.getResponseStatus())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthorityEmergencyDetailResponse getEmergencyDetail(Long emergencyId, String userEmail) {
        Authority authority = validateAuthorityUser(userEmail);
        IncidentAuthority ia = incidentAuthorityRepository
                .findByEmergencyIdAndAuthorityId(emergencyId, authority.getId())
                .orElseThrow(() -> new IllegalArgumentException("Emergency assignment not found for this authority."));

        Emergency emergency = ia.getEmergency();
        AiAnalysis analysis = aiAnalysisRepository.findTopByEmergencyIdOrderByAnalyzedAtDesc(emergency.getId())
                .orElse(null);
        RescueResponse rr = rescueResponseRepository.findByEmergencyIdAndAuthorityId(emergencyId, authority.getId())
                .orElse(null);

        return AuthorityEmergencyDetailResponse.builder()
                .emergencyId(emergency.getId())
                .emergencyType(emergency.getEmergencyType())
                .severity(analysis != null ? analysis.getSeverity() : "UNKNOWN")
                .latitude(emergency.getLatitude())
                .longitude(emergency.getLongitude())
                .address(emergency.getFormattedAddress())
                .description(emergency.getDescription())
                .createdAt(emergency.getCreatedAt())
                .vehicleNumber(emergency.getVehicle() != null ? emergency.getVehicle().getVehicleNumber() : null)
                .reporterName(emergency.getUser() != null ? emergency.getUser().getFullName() : null)
                .reporterPhone(emergency.getUser() != null ? emergency.getUser().getPhone() : null)
                .aiSummary(analysis != null ? analysis.getAiSummary() : null)
                .recommendedServices(
                        analysis != null ? parseJsonList(analysis.getRecommendedServices()) : Collections.emptyList())
                .notificationStatus("SENT")
                .responseStatus(ia.getResponseStatus())
                .notifiedAt(ia.getCreatedAt())
                .acceptedAt(rr != null ? rr.getAcceptedAt() : null)
                .reason(ia.getReason())
                .build();
    }

    @Override
    @Transactional
    public RescueResponseResponse acceptEmergency(Long emergencyId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new SecurityException("User not found: " + userEmail));
        Authority authority = validateAuthorityUser(userEmail);
        IncidentAuthority ia = incidentAuthorityRepository
                .findByEmergencyIdAndAuthorityId(emergencyId, authority.getId())
                .orElseThrow(() -> new IllegalArgumentException("Emergency assignment not found for this authority."));

        statusTransitionService.validateTransition(ia.getResponseStatus(), "ACCEPTED");
        ia.setResponseStatus("ACCEPTED");
        ia.setUpdatedAt(LocalDateTime.now());
        incidentAuthorityRepository.save(ia);

        Emergency emergency = ia.getEmergency();
        RescueResponse rr = rescueResponseRepository.findByEmergencyIdAndAuthorityId(emergencyId, authority.getId())
                .orElse(null);

        if (rr == null) {
            rr = RescueResponse.builder()
                    .emergency(emergency)
                    .authority(authority)
                    .status("ACCEPTED")
                    .acceptedAt(LocalDateTime.now())
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
        } else {
            statusTransitionService.validateTransition(rr.getStatus(), "ACCEPTED");
            rr.setStatus("ACCEPTED");
            rr.setAcceptedAt(LocalDateTime.now());
            rr.setUpdatedAt(LocalDateTime.now());
        }
        rr = rescueResponseRepository.save(rr);
        eventPublisher.publishEvent(new RescueResponseUpdatedEvent(this, rr));

        // Update overall emergency status to ACCEPTED if not already progressed
        if ("CREATED".equals(emergency.getStatus()) || "NOTIFIED".equals(emergency.getStatus())) {
            emergency.setStatus("ACCEPTED");
            emergencyRepository.save(emergency);
        }

        // Audit log
        AuditLog auditLog = AuditLog.builder()
                .user(user)
                .action("EMERGENCY_ACCEPTED")
                .details("Emergency ID " + emergencyId + " accepted by authority " + authority.getName())
                .timestamp(LocalDateTime.now())
                .build();
        auditLogRepository.save(auditLog);

        // Trigger push notifications
        sendPushAlertToReporter(emergency, "Emergency Accepted",
                "Your emergency report has been accepted by " + authority.getName());

        return mapToRescueResponseResponse(rr);
    }

    @Override
    @Transactional
    public void rejectEmergency(Long emergencyId, EmergencyRejectRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new SecurityException("User not found: " + userEmail));
        Authority authority = validateAuthorityUser(userEmail);
        IncidentAuthority ia = incidentAuthorityRepository
                .findByEmergencyIdAndAuthorityId(emergencyId, authority.getId())
                .orElseThrow(() -> new IllegalArgumentException("Emergency assignment not found for this authority."));

        statusTransitionService.validateTransition(ia.getResponseStatus(), "REJECTED");
        ia.setResponseStatus("REJECTED");
        ia.setReason(request.getReason());
        ia.setUpdatedAt(LocalDateTime.now());
        incidentAuthorityRepository.save(ia);

        // Audit log
        AuditLog auditLog = AuditLog.builder()
                .user(user)
                .action("EMERGENCY_REJECTED")
                .details("Emergency ID " + emergencyId + " rejected by authority " + authority.getName()
                        + ". Reason: " + request.getReason())
                .timestamp(LocalDateTime.now())
                .build();
        auditLogRepository.save(auditLog);

        log.info("Emergency {} rejected by authority {}. Reason: {}", emergencyId, authority.getName(),
                request.getReason());
    }

    @Override
    @Transactional
    public RescueResponseResponse assignResponder(Long emergencyId, ResponderAssignmentRequest request,
            String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new SecurityException("User not found: " + userEmail));
        Authority authority = validateAuthorityUser(userEmail);
        RescueResponse rr = rescueResponseRepository.findByEmergencyIdAndAuthorityId(emergencyId, authority.getId())
                .orElseThrow(() -> new IllegalArgumentException("Rescue response not found or not accepted yet."));

        statusTransitionService.validateTransition(rr.getStatus(), "RESPONDER_ASSIGNED");

        rr.setStatus("RESPONDER_ASSIGNED");
        rr.setResponderName(request.getResponderName());
        rr.setResponderContact(request.getResponderContact());
        rr.setVehicleNumber(request.getVehicleNumber());
        rr.setEtaMinutes(request.getEtaMinutes());
        rr.setAssignedAt(LocalDateTime.now());
        rr.setUpdatedAt(LocalDateTime.now());
        rr = rescueResponseRepository.save(rr);
        eventPublisher.publishEvent(new RescueResponseUpdatedEvent(this, rr));

        // Update IncidentAuthority status for inbox consistency
        incidentAuthorityRepository.findByEmergencyIdAndAuthorityId(emergencyId, authority.getId())
                .ifPresent(ia -> {
                    ia.setResponseStatus("RESPONDER_ASSIGNED");
                    ia.setUpdatedAt(LocalDateTime.now());
                    incidentAuthorityRepository.save(ia);
                });

        Emergency emergency = rr.getEmergency();
        if ("ACCEPTED".equals(emergency.getStatus())) {
            emergency.setStatus("RESPONDER_ASSIGNED");
            emergencyRepository.save(emergency);
        }

        // Audit log
        AuditLog auditLog = AuditLog.builder()
                .user(user)
                .action("RESPONDER_ASSIGNED")
                .details("Responder " + request.getResponderName() + " assigned to emergency ID " + emergencyId
                        + " by authority " + authority.getName())
                .timestamp(LocalDateTime.now())
                .build();
        auditLogRepository.save(auditLog);

        // Trigger push notifications
        sendPushAlertToReporter(emergency, "Responder Assigned",
                "Responder " + request.getResponderName() + " has been assigned by "
                        + authority.getName() + ". ETA: " + request.getEtaMinutes() + " mins.");

        return mapToRescueResponseResponse(rr);
    }

    @Override
    @Transactional
    public RescueResponseResponse updateStatus(Long responseId, String newStatus, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new SecurityException("User not found: " + userEmail));
        Authority authority = validateAuthorityUser(userEmail);
        RescueResponse rr = rescueResponseRepository.findById(responseId)
                .orElseThrow(() -> new IllegalArgumentException("Rescue response not found for ID: " + responseId));

        if (!rr.getAuthority().getId().equals(authority.getId())) {
            throw new SecurityException("Authority unauthorized to update this rescue response.");
        }

        statusTransitionService.validateTransition(rr.getStatus(), newStatus);

        rr.setStatus(newStatus.toUpperCase());
        LocalDateTime now = LocalDateTime.now();
        rr.setUpdatedAt(now);

        String upperStatus = newStatus.toUpperCase();
        if ("EN_ROUTE".equals(upperStatus)) {
            rr.setDepartedAt(now);
        } else if ("ARRIVED".equals(upperStatus)) {
            rr.setArrivedAt(now);
        } else if ("RESOLVED".equals(upperStatus) || "CANCELLED".equals(upperStatus)) {
            rr.setCompletedAt(now);
        }

        rr = rescueResponseRepository.save(rr);
        eventPublisher.publishEvent(new RescueResponseUpdatedEvent(this, rr));

        // Sync IncidentAuthority responseStatus
        Emergency emergency = rr.getEmergency();
        incidentAuthorityRepository.findByEmergencyIdAndAuthorityId(emergency.getId(), authority.getId())
                .ifPresent(ia -> {
                    ia.setResponseStatus(upperStatus);
                    ia.setUpdatedAt(now);
                    incidentAuthorityRepository.save(ia);
                });

        // Update overall emergency status to latest state of active responses
        updateEmergencyOverallStatus(emergency);

        // Audit log
        String actionName = "STATUS_UPDATED_" + upperStatus;
        if ("EN_ROUTE".equals(upperStatus)) {
            actionName = "RESPONDER_EN_ROUTE";
        } else if ("ARRIVED".equals(upperStatus)) {
            actionName = "RESPONDER_ARRIVED";
        } else if ("RESOLVED".equals(upperStatus)) {
            actionName = "RESPONDER_RESOLVED";
        }

        AuditLog auditLog = AuditLog.builder()
                .user(user)
                .action(actionName)
                .details("Rescue response ID " + responseId + " status updated to " + upperStatus
                        + " by authority " + authority.getName())
                .timestamp(now)
                .build();
        auditLogRepository.save(auditLog);

        // Trigger push notifications
        String title = "Rescue Update: " + upperStatus;
        String body = "Rescue response status is now " + upperStatus + " for your reported emergency.";
        if ("EN_ROUTE".equals(upperStatus)) {
            title = "Responder En Route";
            body = "Responder is on the way.";
        } else if ("ARRIVED".equals(upperStatus)) {
            title = "Responder Arrived";
            body = "Responder has arrived at the scene.";
        } else if ("RESOLVED".equals(upperStatus)) {
            title = "Emergency Resolved";
            body = "Emergency has been resolved.";
        }
        sendPushAlertToReporter(emergency, title, body);

        return mapToRescueResponseResponse(rr);
    }

    @Override
    @Transactional(readOnly = true)
    public EmergencyTrackingResponse getEmergencyTracking(Long emergencyId, String userEmail) {
        // Can be accessed by reporter, authority, or admins
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new SecurityException("User not found: " + userEmail));
        Emergency emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new IllegalArgumentException("Emergency not found for ID: " + emergencyId));

        // Security check: reporter own check, or authority check, or admin
        boolean isReporter = emergency.getUser().getId().equals(user.getId());
        boolean isAuthority = "AUTHORITY".equalsIgnoreCase(user.getRole());
        boolean isAdmin = "ADMIN".equalsIgnoreCase(user.getRole());

        if (!isReporter && !isAuthority && !isAdmin) {
            throw new SecurityException("Access denied. Not authorized to track this emergency.");
        }

        List<RescueResponse> responses = rescueResponseRepository.findByEmergencyId(emergencyId);
        List<RescueResponseResponse> activeResponses = responses.stream()
                .map(this::mapToRescueResponseResponse)
                .collect(Collectors.toList());

        // Construct timeline
        List<ResponseTimelineEventResponse> timeline = new ArrayList<>();

        // Event 1: Emergency reported
        timeline.add(ResponseTimelineEventResponse.builder()
                .status("CREATED")
                .description("Emergency reported by " + emergency.getUser().getFullName())
                .timestamp(emergency.getCreatedAt())
                .authorityName("System")
                .build());

        // Event 2: Notification sent to authorities
        List<IncidentAuthority> incidentAuthorities = incidentAuthorityRepository.findByEmergencyId(emergencyId);
        for (IncidentAuthority ia : incidentAuthorities) {
            timeline.add(ResponseTimelineEventResponse.builder()
                    .status("NOTIFIED")
                    .description("Authority " + ia.getAuthority().getName() + " notified of emergency.")
                    .timestamp(ia.getCreatedAt())
                    .authorityName(ia.getAuthority().getName())
                    .build());

            if ("REJECTED".equals(ia.getResponseStatus())) {
                timeline.add(ResponseTimelineEventResponse.builder()
                        .status("REJECTED")
                        .description("Rejected. Reason: " + ia.getReason())
                        .timestamp(ia.getUpdatedAt())
                        .authorityName(ia.getAuthority().getName())
                        .build());
            }
        }

        // Timeline for rescue responses transitions
        for (RescueResponse rr : responses) {
            String authName = rr.getAuthority().getName();
            if (rr.getAcceptedAt() != null) {
                timeline.add(ResponseTimelineEventResponse.builder()
                        .status("ACCEPTED")
                        .description("Emergency accepted.")
                        .timestamp(rr.getAcceptedAt())
                        .authorityName(authName)
                        .build());
            }
            if (rr.getAssignedAt() != null) {
                timeline.add(ResponseTimelineEventResponse.builder()
                        .status("RESPONDER_ASSIGNED")
                        .description("Responder " + rr.getResponderName() + " assigned (Vehicle: "
                                + rr.getVehicleNumber() + ").")
                        .timestamp(rr.getAssignedAt())
                        .authorityName(authName)
                        .build());
            }
            if (rr.getDepartedAt() != null) {
                timeline.add(ResponseTimelineEventResponse.builder()
                        .status("EN_ROUTE")
                        .description("Responder dispatched and en route.")
                        .timestamp(rr.getDepartedAt())
                        .authorityName(authName)
                        .build());
            }
            if (rr.getArrivedAt() != null) {
                timeline.add(ResponseTimelineEventResponse.builder()
                        .status("ARRIVED")
                        .description("Responder arrived at the scene.")
                        .timestamp(rr.getArrivedAt())
                        .authorityName(authName)
                        .build());
            }
            if (rr.getCompletedAt() != null) {
                timeline.add(ResponseTimelineEventResponse.builder()
                        .status(rr.getStatus())
                        .description("Rescue response completed with status: " + rr.getStatus())
                        .timestamp(rr.getCompletedAt())
                        .authorityName(authName)
                        .build());
            }
        }

        // Sort by timestamp
        timeline.sort(Comparator.comparing(ResponseTimelineEventResponse::getTimestamp));

        return EmergencyTrackingResponse.builder()
                .emergencyId(emergencyId)
                .overallStatus(emergency.getStatus())
                .createdAt(emergency.getCreatedAt())
                .activeResponses(activeResponses)
                .timeline(timeline)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public RescueResponseResponse getResponseDetail(Long responseId, String userEmail) {
        validateAuthorityUser(userEmail);
        RescueResponse rr = rescueResponseRepository.findById(responseId)
                .orElseThrow(() -> new IllegalArgumentException("Rescue response not found for ID: " + responseId));
        return mapToRescueResponseResponse(rr);
    }

    private void updateEmergencyOverallStatus(Emergency emergency) {
        List<RescueResponse> responses = rescueResponseRepository.findByEmergencyId(emergency.getId());
        if (responses.isEmpty()) {
            return;
        }

        // Rank the statuses to determine the overall progress
        // Transition order: RESOLVED (highest/completed), ARRIVED, EN_ROUTE,
        // RESPONDER_ASSIGNED, ACCEPTED, CREATED
        Map<String, Integer> statusRank = new HashMap<>();
        statusRank.put("CREATED", 0);
        statusRank.put("NOTIFIED", 1);
        statusRank.put("REJECTED", 2);
        statusRank.put("ACCEPTED", 3);
        statusRank.put("RESPONDER_ASSIGNED", 4);
        statusRank.put("EN_ROUTE", 5);
        statusRank.put("ARRIVED", 6);
        statusRank.put("RESOLVED", 7);
        statusRank.put("CANCELLED", 8);

        String bestStatus = "ACCEPTED";
        int maxRank = -1;
        boolean allResolvedOrCancelled = true;

        for (RescueResponse rr : responses) {
            String s = rr.getStatus().toUpperCase();
            if (!"RESOLVED".equals(s) && !"CANCELLED".equals(s)) {
                allResolvedOrCancelled = false;
            }
            int rank = statusRank.getOrDefault(s, -1);
            if (rank > maxRank) {
                maxRank = rank;
                bestStatus = s;
            }
        }

        if (allResolvedOrCancelled) {
            emergency.setStatus("RESOLVED");
        } else {
            emergency.setStatus(bestStatus);
        }

        emergencyRepository.save(emergency);
    }

    private RescueResponseResponse mapToRescueResponseResponse(RescueResponse rr) {
        Long dispatchLatency = null;
        if (rr.getAcceptedAt() != null && rr.getAssignedAt() != null) {
            dispatchLatency = Duration.between(rr.getAcceptedAt(), rr.getAssignedAt()).getSeconds();
        }

        Long travelDuration = null;
        if (rr.getDepartedAt() != null && rr.getArrivedAt() != null) {
            travelDuration = Duration.between(rr.getDepartedAt(), rr.getArrivedAt()).getSeconds();
        }

        Long totalResolution = null;
        if (rr.getAcceptedAt() != null && rr.getCompletedAt() != null) {
            totalResolution = Duration.between(rr.getAcceptedAt(), rr.getCompletedAt()).getSeconds();
        }

        return RescueResponseResponse.builder()
                .responseId(rr.getId())
                .emergencyId(rr.getEmergency() != null ? rr.getEmergency().getId() : null)
                .authorityId(rr.getAuthority() != null ? rr.getAuthority().getId() : null)
                .authorityName(rr.getAuthority() != null ? rr.getAuthority().getName() : null)
                .authorityType(rr.getAuthority() != null ? rr.getAuthority().getAuthorityType() : null)
                .responderName(rr.getResponderName())
                .responderContact(rr.getResponderContact())
                .vehicleNumber(rr.getVehicleNumber())
                .status(rr.getStatus())
                .assignedAt(rr.getAssignedAt())
                .acceptedAt(rr.getAcceptedAt())
                .departedAt(rr.getDepartedAt())
                .arrivedAt(rr.getArrivedAt())
                .completedAt(rr.getCompletedAt())
                .etaMinutes(rr.getEtaMinutes())
                .dispatchLatencySeconds(dispatchLatency)
                .travelDurationSeconds(travelDuration)
                .totalResolutionTimeSeconds(totalResolution)
                .build();
    }

    private void sendPushAlertToReporter(Emergency emergency, String title, String body) {
        User reporter = emergency.getUser();
        if (reporter == null) {
            return;
        }

        // Save notification to DB for persistent log
        Notification notification = Notification.builder()
                .recipientUser(reporter)
                .emergency(emergency)
                .notificationType("SYSTEM")
                .title(title)
                .message(body)
                .deliveryStatus("SENT")
                .createdAt(LocalDateTime.now())
                .build();
        notificationRepository.save(notification);

        List<DeviceToken> tokens = deviceTokenRepository.findByUserAndActiveTrue(reporter);
        for (DeviceToken token : tokens) {
            try {
                Map<String, String> data = new HashMap<>();
                data.put("emergencyId", String.valueOf(emergency.getId()));
                data.put("type", "RESPONSE_UPDATE");

                pushNotificationProvider.send(token.getToken(), title, body, data);
            } catch (Exception e) {
                log.warn("Fail-soft: Failed to send status push notification to device token {}", token.getToken(), e);
            }
        }
    }

    @Override
    @Transactional
    public RescueResponseResponse updateLocation(Long responseId, Double latitude, Double longitude, String userEmail) {
        if (latitude == null || latitude < -90.0 || latitude > 90.0) {
            throw new IllegalArgumentException("Invalid latitude value: " + latitude);
        }
        if (longitude == null || longitude < -180.0 || longitude > 180.0) {
            throw new IllegalArgumentException("Invalid longitude value: " + longitude);
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new SecurityException("User not found: " + userEmail));
        Authority authority = validateAuthorityUser(userEmail);

        RescueResponse rr = rescueResponseRepository.findById(responseId)
                .orElseThrow(() -> new IllegalArgumentException("Rescue response not found for ID: " + responseId));

        if (!rr.getAuthority().getId().equals(authority.getId())) {
            throw new SecurityException("Authority unauthorized to update location for this rescue response.");
        }

        rr.setCurrentLatitude(latitude);
        rr.setCurrentLongitude(longitude);
        rr.setLocationUpdatedAt(LocalDateTime.now());
        rr.setUpdatedAt(LocalDateTime.now());

        rr = rescueResponseRepository.save(rr);
        eventPublisher.publishEvent(new RescueResponseUpdatedEvent(this, rr));

        return mapToRescueResponseResponse(rr);
    }

    @Override
    @Transactional
    public RescueResponseResponse updateEta(Long responseId, Integer etaMinutes, String userEmail) {
        if (etaMinutes == null || etaMinutes < 0) {
            throw new IllegalArgumentException("Invalid ETA value: " + etaMinutes);
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new SecurityException("User not found: " + userEmail));
        Authority authority = validateAuthorityUser(userEmail);

        RescueResponse rr = rescueResponseRepository.findById(responseId)
                .orElseThrow(() -> new IllegalArgumentException("Rescue response not found for ID: " + responseId));

        if (!rr.getAuthority().getId().equals(authority.getId())) {
            throw new SecurityException("Authority unauthorized to update ETA for this rescue response.");
        }

        rr.setEtaMinutes(etaMinutes);
        rr.setUpdatedAt(LocalDateTime.now());

        rr = rescueResponseRepository.save(rr);
        eventPublisher.publishEvent(new RescueResponseUpdatedEvent(this, rr));

        return mapToRescueResponseResponse(rr);
    }
}
