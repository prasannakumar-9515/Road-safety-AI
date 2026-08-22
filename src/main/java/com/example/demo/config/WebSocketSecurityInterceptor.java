package com.example.demo.config;

import com.example.demo.auth.JwtUtil;
import com.example.demo.entity.IncidentAuthority;
import com.example.demo.repository.EmergencyRepository;
import com.example.demo.repository.IncidentAuthorityRepository;
import com.example.demo.repository.RescueResponseRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.Collections;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketSecurityInterceptor implements ChannelInterceptor {

    private final JwtUtil jwtUtil;
    private final EmergencyRepository emergencyRepository;
    private final IncidentAuthorityRepository incidentAuthorityRepository;
    private final RescueResponseRepository rescueResponseRepository;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null) {
            StompCommand command = accessor.getCommand();

            if (StompCommand.CONNECT.equals(command)) {
                String authHeader = accessor.getFirstNativeHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    try {
                        String email = jwtUtil.extractEmail(token);
                        String role = jwtUtil.extractRole(token);

                        if (email != null && jwtUtil.isTokenValid(token, email)) {
                            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                    email,
                                    null,
                                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role)));
                            accessor.setUser(authentication);
                            // Also map authentication details in session attributes for easy claim access
                            accessor.getSessionAttributes().put("email", email);
                            accessor.getSessionAttributes().put("role", role);
                            log.info("WebSocket authenticated user: {}, role: {}", email, role);
                        } else {
                            throw new MessageDeliveryException("Unauthorized: Invalid token");
                        }
                    } catch (Exception e) {
                        throw new MessageDeliveryException("Unauthorized: Token validation failed: " + e.getMessage());
                    }
                } else {
                    throw new MessageDeliveryException("Unauthorized: Missing or malformed Authorization header");
                }
            } else if (StompCommand.SUBSCRIBE.equals(command)) {
                Principal principal = accessor.getUser();
                if (principal == null) {
                    throw new MessageDeliveryException("Unauthorized: Anonymous session cannot subscribe");
                }

                String email = principal.getName();
                String role = null;
                if (accessor.getSessionAttributes() != null) {
                    role = (String) accessor.getSessionAttributes().get("role");
                }
                if (role == null && principal instanceof UsernamePasswordAuthenticationToken) {
                    UsernamePasswordAuthenticationToken auth = (UsernamePasswordAuthenticationToken) principal;
                    role = auth.getAuthorities().stream()
                            .map(r -> r.getAuthority().replace("ROLE_", ""))
                            .findFirst()
                            .orElse(null);
                }

                String destination = accessor.getDestination();
                if (destination != null) {
                    log.info("Checking subscription authorization for user: {}, role: {}, to destination: {}", email,
                            role, destination);
                    authorizeSubscription(email, role, destination);
                }
            }
        }

        return message;
    }

    private void authorizeSubscription(String email, String role, String destination) {
        if ("ADMIN".equalsIgnoreCase(role)) {
            return; // Admins can subscribe to anything
        }

        if (destination.startsWith("/topic/emergencies/") && destination.endsWith("/updates")) {
            String mid = destination.substring("/topic/emergencies/".length(),
                    destination.length() - "/updates".length());
            try {
                Long emergencyId = Long.parseLong(mid);
                if (!isAuthorizedForEmergency(email, role, emergencyId)) {
                    throw new MessageDeliveryException(
                            "Access denied: You are not authorized to subscribe to this emergency updates.");
                }
            } catch (NumberFormatException e) {
                throw new MessageDeliveryException("Access denied: Invalid emergency ID format.");
            }
        } else if (destination.startsWith("/topic/responses/") && destination.endsWith("/location")) {
            String rid = destination.substring("/topic/responses/".length(),
                    destination.length() - "/location".length());
            try {
                Long responseId = Long.parseLong(rid);
                if (!isAuthorizedForResponse(email, role, responseId)) {
                    throw new MessageDeliveryException(
                            "Access denied: You are not authorized to subscribe to this responder location.");
                }
            } catch (NumberFormatException e) {
                throw new MessageDeliveryException("Access denied: Invalid response ID format.");
            }
        } else {
            // Block other topics to be secure
            throw new MessageDeliveryException(
                    "Access denied: Subscription to this top-level destination is disallowed.");
        }
    }

    private boolean isAuthorizedForEmergency(String email, String role, Long emergencyId) {
        // Reporter check
        Optional<String> reporterEmailOpt = emergencyRepository.findUserEmailById(emergencyId);
        if (reporterEmailOpt.isPresent() && email.equalsIgnoreCase(reporterEmailOpt.get())) {
            return true;
        }

        // Authority assigned check
        Optional<IncidentAuthority> incidentAuthOpt = incidentAuthorityRepository
                .findByEmergencyIdAndAuthorityEmail(emergencyId, email);
        if (incidentAuthOpt.isPresent()) {
            return true;
        }

        return false;
    }

    private boolean isAuthorizedForResponse(String email, String role, Long responseId) {
        // Responder authority of the response
        Optional<String> authorityEmailOpt = rescueResponseRepository.findAuthorityEmailById(responseId);
        if (authorityEmailOpt.isPresent() && email.equalsIgnoreCase(authorityEmailOpt.get())) {
            return true;
        }

        // Reporter of corresponding emergency
        Optional<String> reporterEmailOpt = rescueResponseRepository.findReporterEmailById(responseId);
        if (reporterEmailOpt.isPresent() && email.equalsIgnoreCase(reporterEmailOpt.get())) {
            return true;
        }

        // Other authority assigned to this incident (just in case they need to track
        // partner emergency team updates)
        Optional<Long> emergencyIdOpt = rescueResponseRepository.findEmergencyIdById(responseId);
        if (emergencyIdOpt.isPresent()) {
            Optional<IncidentAuthority> incidentAuthOpt = incidentAuthorityRepository
                    .findByEmergencyIdAndAuthorityEmail(emergencyIdOpt.get(), email);
            if (incidentAuthOpt.isPresent()) {
                return true;
            }
        }

        return false;
    }
}
