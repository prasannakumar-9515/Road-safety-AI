package com.example.demo.service.serviceimpl;

import com.example.demo.dto.*;
import com.example.demo.entity.Emergency;
import com.example.demo.entity.Authority;
import com.example.demo.entity.NearbyService;
import com.example.demo.entity.AiAnalysis;
import com.example.demo.repository.EmergencyRepository;
import com.example.demo.repository.AuthorityRepository;
import com.example.demo.repository.NearbyServiceRepository;
import com.example.demo.repository.AiAnalysisRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.EmergencyLocationService;
import com.example.demo.provider.GeocodingProvider;
import com.example.demo.provider.NearbyPlacesProvider;
import com.example.demo.util.DistanceCalculator;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EmergencyLocationServiceImpl implements EmergencyLocationService {

    private static final Logger log = LoggerFactory.getLogger(EmergencyLocationServiceImpl.class);

    private final EmergencyRepository emergencyRepository;
    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final NearbyServiceRepository nearbyServiceRepository;
    private final AiAnalysisRepository aiAnalysisRepository;
    private final GeocodingProvider geocodingProvider;
    private final NearbyPlacesProvider nearbyPlacesProvider;
    private final ObjectMapper objectMapper;

    @Value("${nearby.search.radius-km:10}")
    private double defaultRadiusKm;

    @Value("${nearby.max-results-per-type:5}")
    private int maxResultsPerType;

    public EmergencyLocationServiceImpl(
            EmergencyRepository emergencyRepository,
            UserRepository userRepository,
            AuthorityRepository authorityRepository,
            NearbyServiceRepository nearbyServiceRepository,
            AiAnalysisRepository aiAnalysisRepository,
            GeocodingProvider geocodingProvider,
            NearbyPlacesProvider nearbyPlacesProvider,
            ObjectMapper objectMapper) {

        this.emergencyRepository = emergencyRepository;
        this.userRepository = userRepository;
        this.authorityRepository = authorityRepository;
        this.nearbyServiceRepository = nearbyServiceRepository;
        this.aiAnalysisRepository = aiAnalysisRepository;
        this.geocodingProvider = geocodingProvider;
        this.nearbyPlacesProvider = nearbyPlacesProvider;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public EmergencyLocationResponse saveLocation(String userEmail, Long emergencyId,
            EmergencyLocationRequest request) {
        log.info("Saving location coordinates for emergency ID: {}, User: {}", emergencyId, userEmail);

        validateCoordinates(request.getLatitude(), request.getLongitude());

        var user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Emergency emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new EntityNotFoundException("Emergency not found with ID: " + emergencyId));

        if (!emergency.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException("Emergency not found with ID: " + emergencyId);
        }

        emergency.setLatitude(request.getLatitude());
        emergency.setLongitude(request.getLongitude());
        emergency.setLocationCapturedAt(LocalDateTime.now());

        // Perform reverse geocoding
        String address = geocodingProvider.reverseGeocode(request.getLatitude(), request.getLongitude());
        if (address != null) {
            emergency.setFormattedAddress(address);
        } else {
            log.warn("Reverse geocoding returned empty address for coordinates: {}, {}", request.getLatitude(),
                    request.getLongitude());
        }

        Emergency saved = emergencyRepository.save(emergency);

        return mapToLocationResponse(saved);
    }

    @Override
    public EmergencyLocationResponse getLocation(String userEmail, Long emergencyId) {
        log.info("Retrieving location for emergency ID: {}, User: {}", emergencyId, userEmail);

        var user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Emergency emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new EntityNotFoundException("Emergency not found with ID: " + emergencyId));

        if (!emergency.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException("Emergency not found with ID: " + emergencyId);
        }

        if (emergency.getLatitude() == null || emergency.getLongitude() == null) {
            throw new IllegalArgumentException("Location not set for emergency ID: " + emergencyId);
        }

        return mapToLocationResponse(emergency);
    }

    @Override
    public EmergencyNearbyAuthoritiesResponse getNearbyAuthorities(String userEmail, Long emergencyId,
            Double radiusKm) {
        log.info("Finding nearby authorities for emergency ID: {}, User: {}, Radius: {}", emergencyId, userEmail,
                radiusKm);

        var user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Emergency emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new EntityNotFoundException("Emergency not found with ID: " + emergencyId));

        if (!emergency.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException("Emergency not found with ID: " + emergencyId);
        }

        Double lat = emergency.getLatitude();
        Double lon = emergency.getLongitude();
        if (lat == null || lon == null) {
            throw new IllegalArgumentException("Emergency location must be set before searching nearby services");
        }

        double finalRadiusKm = (radiusKm != null) ? radiusKm : defaultRadiusKm;
        if (finalRadiusKm <= 0 || finalRadiusKm > 50) {
            throw new IllegalArgumentException("Search radius must be between 0 and 50 km");
        }

        // Fetch latest completed AI analysis
        AiAnalysis analysis = aiAnalysisRepository.findTopByEmergencyIdOrderByAnalyzedAtDesc(emergencyId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "AI analysis must be completed before searching for nearby services"));

        List<String> requiredServices = fromJsonList(analysis.getRecommendedServices());
        if (requiredServices.isEmpty()) {
            return EmergencyNearbyAuthoritiesResponse.builder()
                    .emergencyId(emergencyId)
                    .location(mapToLocationResponse(emergency))
                    .severity(analysis.getSeverity())
                    .requiredServiceTypes(Collections.emptyList())
                    .nearbyAuthorities(Collections.emptyList())
                    .warnings(List.of("No recommended service types determined by AI analysis."))
                    .build();
        }

        List<NearbyAuthorityResponse> allResults = new ArrayList<>();
        List<String> warnings = new ArrayList<>();

        // Group by service type to limit items per category
        for (String serviceType : requiredServices) {
            List<NearbyAuthorityResponse> categoryAuthorities = new ArrayList<>();

            // 1. Database Authority search
            List<Authority> dbAuthorities = authorityRepository.findAll().stream()
                    .filter(auth -> auth.getActive() != null && auth.getActive())
                    .filter(auth -> matchesAuthorityType(serviceType, auth.getAuthorityType()))
                    .filter(auth -> auth.getLatitude() != null && auth.getLongitude() != null)
                    .toList();

            for (Authority auth : dbAuthorities) {
                double dist = DistanceCalculator.calculateDistance(lat, lon, auth.getLatitude(), auth.getLongitude());
                if (dist <= finalRadiusKm) {
                    categoryAuthorities.add(NearByMapper.mapFromAuthority(auth, dist));
                }
            }

            // 2. Database NearbyService search
            List<NearbyService> dbNearbyServices = nearbyServiceRepository.findAll().stream()
                    .filter(srv -> matchesNearbyServiceType(serviceType, srv.getServiceType()))
                    .filter(srv -> srv.getLatitude() != null && srv.getLongitude() != null)
                    .toList();

            for (NearbyService srv : dbNearbyServices) {
                double dist = DistanceCalculator.calculateDistance(lat, lon, srv.getLatitude(), srv.getLongitude());
                if (dist <= finalRadiusKm) {
                    categoryAuthorities.add(NearByMapper.mapFromNearbyService(srv, dist));
                }
            }

            // 3. External provider query (OSM Overpass API)
            try {
                List<NearbyPlace> externalPlaces = nearbyPlacesProvider.searchNearby(lat, lon, serviceType,
                        finalRadiusKm);
                for (NearbyPlace place : externalPlaces) {
                    double dist = DistanceCalculator.calculateDistance(lat, lon, place.getLatitude(),
                            place.getLongitude());
                    if (dist <= finalRadiusKm) {
                        categoryAuthorities.add(NearByMapper.mapFromPlace(place, dist));
                    }
                }
            } catch (Exception e) {
                log.error("External search failed for service type {}: {}", serviceType, e.getMessage());
                warnings.add("Failed to query external listings for service type: " + serviceType);
            }

            // Sort and take top N for this category
            List<NearbyAuthorityResponse> limitedCategory = categoryAuthorities.stream()
                    .filter(this.distinctByKeys(NearbyAuthorityResponse::getName, NearbyAuthorityResponse::getLatitude,
                            NearbyAuthorityResponse::getLongitude))
                    .sorted(Comparator.comparingDouble(NearbyAuthorityResponse::getDistanceKm))
                    .limit(maxResultsPerType)
                    .toList();

            allResults.addAll(limitedCategory);
        }

        // Final sort of all categories nearest to farthest
        List<NearbyAuthorityResponse> sortedResults = allResults.stream()
                .sorted(Comparator.comparingDouble(NearbyAuthorityResponse::getDistanceKm))
                .toList();

        return EmergencyNearbyAuthoritiesResponse.builder()
                .emergencyId(emergencyId)
                .location(mapToLocationResponse(emergency))
                .severity(analysis.getSeverity())
                .requiredServiceTypes(requiredServices)
                .nearbyAuthorities(sortedResults)
                .warnings(warnings)
                .build();
    }

    private void validateCoordinates(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            throw new IllegalArgumentException("Coordinates cannot be null");
        }
        if (Double.isNaN(latitude) || Double.isInfinite(latitude) ||
                Double.isNaN(longitude) || Double.isInfinite(longitude)) {
            throw new IllegalArgumentException("Coordinates must be valid numeric values");
        }
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90 degrees");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180 degrees");
        }
    }

    private EmergencyLocationResponse mapToLocationResponse(Emergency emergency) {
        return EmergencyLocationResponse.builder()
                .emergencyId(emergency.getId())
                .latitude(emergency.getLatitude())
                .longitude(emergency.getLongitude())
                .formattedAddress(emergency.getFormattedAddress())
                .capturedAt(emergency.getLocationCapturedAt())
                .build();
    }

    private boolean matchesAuthorityType(String aiType, String dbType) {
        if (aiType == null || dbType == null)
            return false;
        String a = aiType.toUpperCase();
        String d = dbType.toUpperCase();
        switch (a) {
            case "POLICE":
                return d.equals("POLICE");
            case "AMBULANCE":
                return d.equals("AMBULANCE");
            case "HOSPITAL":
                return d.equals("HOSPITAL");
            case "FIRE_RESCUE":
                return d.equals("FIRE") || d.equals("RESCUE_TEAM");
            case "ROADSIDE_ASSISTANCE":
                return d.equals("MECHANIC");
            default:
                return false;
        }
    }

    private boolean matchesNearbyServiceType(String aiType, String dbType) {
        if (aiType == null || dbType == null)
            return false;
        String a = aiType.toUpperCase();
        String d = dbType.toUpperCase();
        switch (a) {
            case "POLICE":
                return d.equals("POLICE");
            case "AMBULANCE":
                return d.equals("AMBULANCE");
            case "HOSPITAL":
                return d.equals("HOSPITAL");
            case "FIRE_RESCUE":
                return d.equals("FIRE");
            case "ROADSIDE_ASSISTANCE":
                return d.equals("MECHANIC");
            default:
                return false;
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> fromJsonList(String json) {
        if (json == null || json.isBlank())
            return List.of();
        try {
            return objectMapper.readValue(json, List.class);
        } catch (JsonProcessingException e) {
            return Arrays.asList(json.split(","));
        }
    }

    @SafeVarargs
    private final java.util.function.Predicate<NearbyAuthorityResponse> distinctByKeys(
            java.util.function.Function<NearbyAuthorityResponse, ?>... keyExtractors) {
        final Map<List<?>, Boolean> seen = new java.util.concurrent.ConcurrentHashMap<>();
        return t -> {
            List<?> keys = Arrays.stream(keyExtractors)
                    .map(ke -> {
                        Object val = ke.apply(t);
                        if (val instanceof Double) {
                            return Math.round((Double) val * 1000.0) / 1000.0; // round to 3 decimal places for
                                                                               // coordinate comparisons (approx 100m)
                        }
                        return val;
                    })
                    .collect(Collectors.toList());
            return seen.putIfAbsent(keys, Boolean.TRUE) == null;
        };
    }

    // Static Mapper helper class to map various entities to DTO responses
    private static class NearByMapper {
        static NearbyAuthorityResponse mapFromAuthority(Authority auth, double distance) {
            String serviceType = auth.getAuthorityType();
            if ("FIRE".equals(serviceType))
                serviceType = "FIRE_RESCUE";
            if ("MECHANIC".equals(serviceType))
                serviceType = "ROADSIDE_ASSISTANCE";

            String callUri = (auth.getPhone() != null && !auth.getPhone().trim().isEmpty())
                    ? "tel:" + auth.getPhone().trim()
                    : null;

            return NearbyAuthorityResponse.builder()
                    .name(auth.getName())
                    .serviceType(serviceType)
                    .phone(auth.getPhone())
                    .address(auth.getAddress())
                    .latitude(auth.getLatitude())
                    .longitude(auth.getLongitude())
                    .distanceKm(Math.round(distance * 100.0) / 100.0) // 2 decimals
                    .navigationUrl(getGoogleMapsDirUrl(auth.getLatitude(), auth.getLongitude()))
                    .callAvailable(callUri != null)
                    .build();
        }

        static NearbyAuthorityResponse mapFromNearbyService(NearbyService srv, double distance) {
            String serviceType = srv.getServiceType();
            if ("FIRE".equals(serviceType))
                serviceType = "FIRE_RESCUE";
            if ("MECHANIC".equals(serviceType))
                serviceType = "ROADSIDE_ASSISTANCE";

            String callUri = (srv.getPhone() != null && !srv.getPhone().trim().isEmpty())
                    ? "tel:" + srv.getPhone().trim()
                    : null;

            return NearbyAuthorityResponse.builder()
                    .name(srv.getServiceName())
                    .serviceType(serviceType)
                    .phone(srv.getPhone())
                    .address(srv.getAddress())
                    .latitude(srv.getLatitude())
                    .longitude(srv.getLongitude())
                    .distanceKm(Math.round(distance * 100.0) / 100.0) // 2 decimals
                    .navigationUrl(getGoogleMapsDirUrl(srv.getLatitude(), srv.getLongitude()))
                    .callAvailable(callUri != null)
                    .build();
        }

        static NearbyAuthorityResponse mapFromPlace(NearbyPlace place, double distance) {
            String callUri = (place.getPhone() != null && !place.getPhone().trim().isEmpty())
                    ? "tel:" + place.getPhone().trim()
                    : null;

            return NearbyAuthorityResponse.builder()
                    .name(place.getName())
                    .serviceType(place.getServiceType())
                    .phone(place.getPhone())
                    .address(place.getAddress())
                    .latitude(place.getLatitude())
                    .longitude(place.getLongitude())
                    .distanceKm(Math.round(distance * 100.0) / 100.0)
                    .navigationUrl(getGoogleMapsDirUrl(place.getLatitude(), place.getLongitude()))
                    .callAvailable(callUri != null)
                    .build();
        }

        private static String getGoogleMapsDirUrl(double lat, double lon) {
            return String.format(Locale.US, "https://www.google.com/maps/dir/?api=1&destination=%.6f,%.6f", lat, lon);
        }
    }
}
