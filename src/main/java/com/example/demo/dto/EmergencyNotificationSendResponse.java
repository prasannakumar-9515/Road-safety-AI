package com.example.demo.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmergencyNotificationSendResponse {
    private Long emergencyId;
    private String batchId;
    private String status; // COMPLETED, PARTIAL, FAILED, NO_PUSH_RECIPIENTS
    private int totalRecipients;
    private int sent;
    private int failed;
    private int pushUnavailable;
    private List<EmergencyNotificationRecipientResult> results;
}
