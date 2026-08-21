package com.example.demo.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PushSendResult {
    private boolean success;
    private String providerMessageId;
    private String errorCode;
    private String errorMessage;
}
