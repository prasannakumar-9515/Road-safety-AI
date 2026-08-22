package com.example.demo.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NearbyPlace {
    private String name;
    private String serviceType;
    private String phone;
    private String address;
    private Double latitude;
    private Double longitude;
}
