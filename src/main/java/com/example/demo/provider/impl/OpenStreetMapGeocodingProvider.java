package com.example.demo.provider.impl;

import com.example.demo.provider.GeocodingProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;
import java.util.Map;

@Component
public class OpenStreetMapGeocodingProvider implements GeocodingProvider {

    private static final Logger log = LoggerFactory.getLogger(OpenStreetMapGeocodingProvider.class);
    private final WebClient webClient;

    public OpenStreetMapGeocodingProvider() {
        this.webClient = WebClient.builder()
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader("User-Agent", "RoadSafetyGuardianAI/1.0 (prasannakumar.guardianapi@example.com)")
                .defaultHeader("Accept", "application/json")
                .build();
    }

    @Override
    public String reverseGeocode(double latitude, double longitude) {
        log.info("Requesting reverse geocoding for coordinates: {}, {}", latitude, longitude);
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = this.webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/reverse")
                            .queryParam("lat", latitude)
                            .queryParam("lon", longitude)
                            .queryParam("format", "json")
                            .queryParam("accept-language", "en")
                            .build())
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();

            if (response != null && response.containsKey("display_name")) {
                return (String) response.get("display_name");
            }
        } catch (Exception e) {
            log.error("Failed to reverse geocode coordinates {}, {}: {}", latitude, longitude, e.getMessage());
        }
        return null;
    }
}
