package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceTokenRequest {

    @NotBlank(message = "Token is required")
    private String token;

    @NotBlank(message = "Platform is required")
    private String platform; // ANDROID, IOS, WEB
}
