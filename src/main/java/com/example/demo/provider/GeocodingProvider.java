package com.example.demo.provider;

public interface GeocodingProvider {
    /**
     * Resolves latitude and longitude coordinates into a human-readable display
     * address.
     *
     * @param latitude  the latitude (-90 to 90)
     * @param longitude the longitude (-180 to 180)
     * @return the formatted address string, or null/empty if geocoding fails.
     */
    String reverseGeocode(double latitude, double longitude);
}
