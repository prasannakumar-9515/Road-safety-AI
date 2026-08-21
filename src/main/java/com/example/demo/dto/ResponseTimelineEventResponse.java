package com.example.demo.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseTimelineEventResponse {
    private String status;
    private String description;
    private LocalDateTime timestamp;
    private String authorityName;
}
