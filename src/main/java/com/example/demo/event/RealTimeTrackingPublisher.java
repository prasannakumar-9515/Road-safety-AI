package com.example.demo.event;

import com.example.demo.dto.RescueResponseResponse;
import com.example.demo.dto.ResponderLocationUpdatePayload;
import com.example.demo.entity.RescueResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class RealTimeTrackingPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleRescueResponseUpdated(RescueResponseUpdatedEvent event) {
        RescueResponse rr = event.getRescueResponse();
        if (rr == null) {
            return;
        }

        Long emergencyId = rr.getEmergency() != null ? rr.getEmergency().getId() : null;
        if (emergencyId == null) {
            log.warn("RescueResponse updated event has no associated emergency ID. Cannot broadcast.");
            return;
        }

        // Map RescueResponse to RescueResponseResponse DTO
        RescueResponseResponse dto = mapToResponse(rr);

        // Destination 1: status update
        String statusTopic = "/topic/emergencies/" + emergencyId + "/updates";
        log.info("Broadcasting rescue response status update to {}: {}", statusTopic, dto.getStatus());
        messagingTemplate.convertAndSend(statusTopic, dto);

        // Destination 2: location update (if present)
        if (rr.getCurrentLatitude() != null && rr.getCurrentLongitude() != null) {
            ResponderLocationUpdatePayload locPayload = ResponderLocationUpdatePayload.builder()
                    .responseId(rr.getId())
                    .emergencyId(emergencyId)
                    .latitude(rr.getCurrentLatitude())
                    .longitude(rr.getCurrentLongitude())
                    .locationUpdatedAt(rr.getLocationUpdatedAt())
                    .build();

            String locationTopic = "/topic/responses/" + rr.getId() + "/location";
            log.info("Broadcasting responder location to {}: {}, {}", locationTopic, locPayload.getLatitude(),
                    locPayload.getLongitude());
            messagingTemplate.convertAndSend(locationTopic, locPayload);
        }
    }

    private RescueResponseResponse mapToResponse(RescueResponse rr) {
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
}
