package com.example.demo.provider;

import com.example.demo.dto.NearbyPlace;
import java.util.List;

public interface NearbyPlacesProvider {
    /**
     * Searches for nearby POIs/services around a specific coordinate within a given
     * radius.
     *
     * @param latitude    the latitude coordinate
     * @param longitude   the longitude coordinate
     * @param serviceType the recommended service category (e.g., POLICE, HOSPITAL,
     *                    etc.)
     * @param radiusKm    the search radius in kilometers
     * @return a list of matching NearbyPlace structures (empty list on error or no
     *         results).
     */
    List<NearbyPlace> searchNearby(double latitude, double longitude, String serviceType, double radiusKm);
}
