package com.example.demo.provider.impl;

import com.example.demo.dto.NearbyPlace;
import com.example.demo.provider.NearbyPlacesProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import java.time.Duration;
import java.util.*;

@Component
public class OpenStreetMapNearbyPlacesProvider implements NearbyPlacesProvider {

    private static final Logger log = LoggerFactory.getLogger(OpenStreetMapNearbyPlacesProvider.class);
    private final WebClient webClient;

    public OpenStreetMapNearbyPlacesProvider() {
        this.webClient = WebClient.builder()
                .baseUrl("https://overpass-api.de/api")
                .defaultHeader("User-Agent", "RoadSafetyGuardianAI/1.0 (prasannakumar.guardianapi@example.com)")
                .build();
    }

    @Override
    public List<NearbyPlace> searchNearby(double latitude, double longitude, String serviceType, double radiusKm) {
        log.info("Searching OSM for serviceType: {} around lat: {}, lon: {} within radius: {} km",
                serviceType, latitude, longitude, radiusKm);

        String selector = getOverpassSelector(serviceType, radiusKm * 1000, latitude, longitude);
        if (selector.isEmpty()) {
            return Collections.emptyList();
        }

        String query = "[out:json][timeout:25];\n" +
                "(\n" +
                selector +
                ");\n" +
                "out center;";

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = this.webClient.post()
                    .uri("/interpreter")
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .body(BodyInserters.fromFormData("data", query))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            if (response == null || !response.containsKey("elements")) {
                return Collections.emptyList();
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> elements = (List<Map<String, Object>>) response.get("elements");
            List<NearbyPlace> places = new ArrayList<>();

            for (Map<String, Object> element : elements) {
                try {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> tags = (Map<String, Object>) element.get("tags");
                    if (tags == null) {
                        continue;
                    }

                    String name = (String) tags.get("name");
                    if (name == null || name.trim().isEmpty()) {
                        name = getDefaultNameForType(serviceType);
                    }

                    Double lat = null;
                    Double lon = null;
                    if (element.containsKey("lat") && element.containsKey("lon")) {
                        lat = ((Number) element.get("lat")).doubleValue();
                        lon = ((Number) element.get("lon")).doubleValue();
                    } else if (element.containsKey("center")) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> center = (Map<String, Object>) element.get("center");
                        if (center != null) {
                            lat = ((Number) center.get("lat")).doubleValue();
                            lon = ((Number) center.get("lon")).doubleValue();
                        }
                    }

                    if (lat == null || lon == null) {
                        continue;
                    }

                    String phone = getPhoneFromTags(tags);
                    String address = getAddressFromTags(tags);

                    places.add(NearbyPlace.builder()
                            .name(name)
                            .serviceType(serviceType)
                            .phone(phone)
                            .address(address)
                            .latitude(lat)
                            .longitude(lon)
                            .build());
                } catch (Exception e) {
                    log.warn("Skipping malformed OSM element: {}", e.getMessage());
                }
            }

            return places;

        } catch (Exception e) {
            log.error("OSM Overpass query failed for type {}: {}", serviceType, e.getMessage());
            throw new RuntimeException("OSM Overpass query failed", e);
        }
    }

    private String getOverpassSelector(String serviceType, double radiusMeters, double lat, double lon) {
        String radiusStr = String.format(Locale.US, "%.1f", radiusMeters);
        String coordStr = String.format(Locale.US, "%.6f,%.6f", lat, lon);

        switch (serviceType.toUpperCase()) {
            case "POLICE":
                return "  node[\"amenity\"=\"police\"](around:" + radiusStr + "," + coordStr + ");\n" +
                        "  way[\"amenity\"=\"police\"](around:" + radiusStr + "," + coordStr + ");\n";
            case "HOSPITAL":
                return "  node[\"amenity\"=\"hospital\"](around:" + radiusStr + "," + coordStr + ");\n" +
                        "  way[\"amenity\"=\"hospital\"](around:" + radiusStr + "," + coordStr + ");\n" +
                        "  node[\"amenity\"=\"clinic\"](around:" + radiusStr + "," + coordStr + ");\n" +
                        "  way[\"amenity\"=\"clinic\"](around:" + radiusStr + "," + coordStr + ");\n";
            case "FIRE_RESCUE":
                return "  node[\"amenity\"=\"fire_station\"](around:" + radiusStr + "," + coordStr + ");\n" +
                        "  way[\"amenity\"=\"fire_station\"](around:" + radiusStr + "," + coordStr + ");\n";
            case "AMBULANCE":
                return "  node[\"amenity\"=\"ambulance_station\"](around:" + radiusStr + "," + coordStr + ");\n" +
                        "  node[\"emergency\"=\"ambulance_station\"](around:" + radiusStr + "," + coordStr + ");\n";
            case "ROADSIDE_ASSISTANCE":
                return "  node[\"shop\"=\"car_repair\"](around:" + radiusStr + "," + coordStr + ");\n" +
                        "  way[\"shop\"=\"car_repair\"](around:" + radiusStr + "," + coordStr + ");\n" +
                        "  node[\"amenity\"=\"car_repair\"](around:" + radiusStr + "," + coordStr + ");\n" +
                        "  way[\"amenity\"=\"car_repair\"](around:" + radiusStr + "," + coordStr + ");\n";
            default:
                return "";
        }
    }

    private String getDefaultNameForType(String serviceType) {
        switch (serviceType.toUpperCase()) {
            case "POLICE":
                return "Police Station";
            case "HOSPITAL":
                return "Hospital";
            case "FIRE_RESCUE":
                return "Fire Station";
            case "AMBULANCE":
                return "Ambulance Station";
            case "ROADSIDE_ASSISTANCE":
                return "Car Repair Shop";
            default:
                return "Emergency Service";
        }
    }

    private String getPhoneFromTags(Map<String, Object> tags) {
        String[] phoneKeys = { "phone", "contact:phone", "phone:emergency", "emergency:phone" };
        for (String key : phoneKeys) {
            String value = (String) tags.get(key);
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return null;
    }

    private String getAddressFromTags(Map<String, Object> tags) {
        String fullAddress = (String) tags.get("addr:full");
        if (fullAddress != null && !fullAddress.trim().isEmpty()) {
            return fullAddress.trim();
        }

        String street = (String) tags.get("addr:street");
        String houseNumber = (String) tags.get("addr:housenumber");
        String city = (String) tags.get("addr:city");
        String postcode = (String) tags.get("addr:postcode");

        StringJoiner sj = new StringJoiner(", ");
        if (houseNumber != null && !houseNumber.trim().isEmpty()) {
            sj.add(houseNumber.trim());
        }
        if (street != null && !street.trim().isEmpty()) {
            sj.add(street.trim());
        }
        if (city != null && !city.trim().isEmpty()) {
            sj.add(city.trim());
        }
        if (postcode != null && !postcode.trim().isEmpty()) {
            sj.add(postcode.trim());
        }

        if (sj.length() > 0) {
            return sj.toString();
        }

        return null;
    }
}
