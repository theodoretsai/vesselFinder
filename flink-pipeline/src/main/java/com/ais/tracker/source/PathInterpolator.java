package com.ais.tracker.source;

import com.ais.tracker.model.Coordinate;
import com.ais.tracker.model.Waypoint;

/**
 * Utility class for interpolating vessel positions along routes.
 * Handles great-circle distance calculations and position interpolation.
 */
public class PathInterpolator {
    
    private static final double EARTH_RADIUS_KM = 6371.0;
    private static final double KM_TO_NAUTICAL_MILES = 0.539957;
    
    /**
     * Calculate distance traveled based on speed and elapsed time.
     * Speed is in knots, time is in milliseconds.
     * Returns distance in kilometers.
     */
    public static double calculateDistanceTraveled(double speedKnots, long elapsedMs) {
        // Convert knots to km/h: 1 knot = 1.852 km/h
        double speedKmh = speedKnots * 1.852;
        
        // Convert milliseconds to hours
        double elapsedHours = elapsedMs / (1000.0 * 3600.0);
        
        // Distance = speed * time
        return speedKmh * elapsedHours;
    }
    
    /**
     * Calculate progress toward waypoint (0.0 to 1.0+).
     * Returns how far along the path from current to waypoint we've traveled.
     */
    public static double calculateProgress(Coordinate current, Waypoint waypoint, double distanceTraveledKm) {
        double distanceToWaypoint = calculateGreatCircleDistance(
            current.getLatitude(), current.getLongitude(),
            waypoint.getLatitude(), waypoint.getLongitude()
        );
        
        if (distanceToWaypoint <= 0.001) {
            return 1.0; // Already at waypoint
        }
        
        return distanceTraveledKm / distanceToWaypoint;
    }
    
    /**
     * Interpolate position between current and waypoint.
     * Progress should be between 0.0 and 1.0.
     */
    public static Coordinate interpolatePosition(Coordinate current, Waypoint waypoint, double progress) {
        if (progress <= 0.0) {
            return current;
        }
        if (progress >= 1.0) {
            return new Coordinate(waypoint.getLatitude(), waypoint.getLongitude());
        }
        
        // Use spherical linear interpolation (slerp) for great-circle paths
        double lat1 = Math.toRadians(current.getLatitude());
        double lon1 = Math.toRadians(current.getLongitude());
        double lat2 = Math.toRadians(waypoint.getLatitude());
        double lon2 = Math.toRadians(waypoint.getLongitude());
        
        // Calculate angular distance
        double dLon = lon2 - lon1;
        double a = Math.sin((lat2 - lat1) / 2) * Math.sin((lat2 - lat1) / 2) +
                   Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        // Interpolate
        double A = Math.sin((1 - progress) * c) / Math.sin(c);
        double B = Math.sin(progress * c) / Math.sin(c);
        
        double x = A * Math.cos(lat1) * Math.cos(lon1) + B * Math.cos(lat2) * Math.cos(lon2);
        double y = A * Math.cos(lat1) * Math.sin(lon1) + B * Math.cos(lat2) * Math.sin(lon2);
        double z = A * Math.sin(lat1) + B * Math.sin(lat2);
        
        double lat = Math.atan2(z, Math.sqrt(x * x + y * y));
        double lon = Math.atan2(y, x);
        
        return new Coordinate(Math.toDegrees(lat), Math.toDegrees(lon));
    }
    
    /**
     * Calculate course (bearing) from current position to waypoint.
     * Returns bearing in degrees (0-360).
     */
    public static double calculateCourse(Coordinate current, Waypoint waypoint) {
        double lat1 = Math.toRadians(current.getLatitude());
        double lon1 = Math.toRadians(current.getLongitude());
        double lat2 = Math.toRadians(waypoint.getLatitude());
        double lon2 = Math.toRadians(waypoint.getLongitude());
        
        double dLon = lon2 - lon1;
        
        double y = Math.sin(dLon) * Math.cos(lat2);
        double x = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLon);
        
        double bearing = Math.toDegrees(Math.atan2(y, x));
        
        // Normalize to 0-360
        return (bearing + 360) % 360;
    }
    
    /**
     * Calculate great-circle distance between two points in kilometers.
     */
    public static double calculateGreatCircleDistance(double lat1, double lon1, double lat2, double lon2) {
        double lat1Rad = Math.toRadians(lat1);
        double lon1Rad = Math.toRadians(lon1);
        double lat2Rad = Math.toRadians(lat2);
        double lon2Rad = Math.toRadians(lon2);
        
        double dLat = lat2Rad - lat1Rad;
        double dLon = lon2Rad - lon1Rad;
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS_KM * c;
    }
}
