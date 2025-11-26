package com.ais.tracker.util;

/**
 * Utility class for geographic calculations.
 */
public class GeoUtils {
    
    private static final double EARTH_RADIUS_KM = 6371.0;
    private static final double KM_TO_NAUTICAL_MILES = 0.539957;
    
    /**
     * Calculate great circle distance between two points using Haversine formula.
     * 
     * @param lat1 Latitude of first point in degrees
     * @param lon1 Longitude of first point in degrees
     * @param lat2 Latitude of second point in degrees
     * @param lon2 Longitude of second point in degrees
     * @return Distance in nautical miles
     */
    public static double calculateDistanceNauticalMiles(double lat1, double lon1, double lat2, double lon2) {
        // Convert to radians
        double lat1Rad = Math.toRadians(lat1);
        double lon1Rad = Math.toRadians(lon1);
        double lat2Rad = Math.toRadians(lat2);
        double lon2Rad = Math.toRadians(lon2);
        
        // Haversine formula
        double dLat = lat2Rad - lat1Rad;
        double dLon = lon2Rad - lon1Rad;
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        double distanceKm = EARTH_RADIUS_KM * c;
        
        return distanceKm * KM_TO_NAUTICAL_MILES;
    }
}
