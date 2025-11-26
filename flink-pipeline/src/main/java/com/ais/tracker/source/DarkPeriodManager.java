package com.ais.tracker.source;

import com.ais.tracker.model.Coordinate;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Manages AIS blackout (dark period) logic for specific geographic zones.
 * Handles Philippines boundary zone and Ethiopia region detection.
 */
public class DarkPeriodManager {
    
    // Ethiopia dark zone center
    private static final double ETHIOPIA_LAT = 9.0;
    private static final double ETHIOPIA_LON = 40.0;
    
    // Philippines boundary zone center
    private static final double PHILIPPINES_LAT = 12.0;
    private static final double PHILIPPINES_LON = 130.0;
    
    private final double ethiopiaRadiusKm;
    private final double philippinesRadiusKm;
    private final long darkPeriodMinMs;
    private final long darkPeriodMaxMs;
    
    public DarkPeriodManager(double ethiopiaRadiusKm, double philippinesRadiusKm,
                            long darkPeriodMinMs, long darkPeriodMaxMs) {
        this.ethiopiaRadiusKm = ethiopiaRadiusKm;
        this.philippinesRadiusKm = philippinesRadiusKm;
        this.darkPeriodMinMs = darkPeriodMinMs;
        this.darkPeriodMaxMs = darkPeriodMaxMs;
    }
    
    /**
     * Check if a position is within the Philippines dark zone.
     * 
     * @param latitude Vessel latitude
     * @param longitude Vessel longitude
     * @return true if in Philippines dark zone
     */
    public boolean isInPhilippinesDarkZone(double latitude, double longitude) {
        Coordinate position = new Coordinate(latitude, longitude);
        Coordinate philippinesCenter = new Coordinate(PHILIPPINES_LAT, PHILIPPINES_LON);
        
        double distanceKm = position.distanceTo(philippinesCenter) * 1.852; // Convert NM to km
        return distanceKm <= philippinesRadiusKm;
    }
    
    /**
     * Check if a position is within the Ethiopia dark zone.
     * 
     * @param latitude Vessel latitude
     * @param longitude Vessel longitude
     * @return true if in Ethiopia dark zone
     */
    public boolean isInEthiopiaDarkZone(double latitude, double longitude) {
        Coordinate position = new Coordinate(latitude, longitude);
        Coordinate ethiopiaCenter = new Coordinate(ETHIOPIA_LAT, ETHIOPIA_LON);
        
        double distanceKm = position.distanceTo(ethiopiaCenter) * 1.852; // Convert NM to km
        return distanceKm <= ethiopiaRadiusKm;
    }
    
    /**
     * Check if a position is in any dark zone.
     * 
     * @param latitude Vessel latitude
     * @param longitude Vessel longitude
     * @return true if in any dark zone
     */
    public boolean isInDarkZone(double latitude, double longitude) {
        return isInPhilippinesDarkZone(latitude, longitude) || 
               isInEthiopiaDarkZone(latitude, longitude);
    }
    
    /**
     * Generate a randomized dark period duration.
     * 
     * @return Duration in milliseconds
     */
    public long generateDarkPeriodDuration() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        long range = darkPeriodMaxMs - darkPeriodMinMs;
        return darkPeriodMinMs + random.nextLong(range + 1);
    }
    
    /**
     * Generate a reappearance location within the specified radius of the last known position.
     * For Philippines zone: reappear on international waters (east)
     * For Ethiopia zone: reappear outside the dark zone
     * 
     * @param lastKnownPosition Last known position before dark period
     * @param isPhilippinesZone true if exiting Philippines zone, false if Ethiopia
     * @return Reappearance coordinate
     */
    public Coordinate generateReappearanceLocation(Coordinate lastKnownPosition, boolean isPhilippinesZone) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        
        // Generate random distance (0 to max radius) and bearing
        double maxRadiusNM = isPhilippinesZone ? 
                            (philippinesRadiusKm / 1.852) : 
                            (ethiopiaRadiusKm / 1.852);
        
        double distanceNM = random.nextDouble() * maxRadiusNM;
        double bearing = random.nextDouble() * 360.0;
        
        // Calculate reappearance position
        Coordinate reappearance = moveCoordinate(lastKnownPosition, bearing, distanceNM);
        
        // For Philippines: ensure we're on international waters (east of Philippines)
        if (isPhilippinesZone && reappearance.getLongitude() < PHILIPPINES_LON) {
            reappearance = new Coordinate(reappearance.getLatitude(), 
                                         PHILIPPINES_LON + (PHILIPPINES_LON - reappearance.getLongitude()));
        }
        
        // For Ethiopia: ensure we're outside the dark zone
        if (!isPhilippinesZone) {
            while (isInEthiopiaDarkZone(reappearance.getLatitude(), reappearance.getLongitude())) {
                distanceNM = random.nextDouble() * maxRadiusNM;
                bearing = random.nextDouble() * 360.0;
                reappearance = moveCoordinate(lastKnownPosition, bearing, distanceNM);
            }
        }
        
        return reappearance;
    }
    
    /**
     * Move a coordinate by a given distance and bearing.
     * 
     * @param start Starting coordinate
     * @param bearing Bearing in degrees (0-360)
     * @param distanceNM Distance in nautical miles
     * @return New coordinate
     */
    private Coordinate moveCoordinate(Coordinate start, double bearing, double distanceNM) {
        double lat1 = Math.toRadians(start.getLatitude());
        double lon1 = Math.toRadians(start.getLongitude());
        double brng = Math.toRadians(bearing);
        
        double earthRadiusNM = 3440.065;
        double angularDistance = distanceNM / earthRadiusNM;
        
        double lat2 = Math.asin(Math.sin(lat1) * Math.cos(angularDistance) +
                               Math.cos(lat1) * Math.sin(angularDistance) * Math.cos(brng));
        
        double lon2 = lon1 + Math.atan2(Math.sin(brng) * Math.sin(angularDistance) * Math.cos(lat1),
                                        Math.cos(angularDistance) - Math.sin(lat1) * Math.sin(lat2));
        
        double newLat = Math.toDegrees(lat2);
        double newLon = Math.toDegrees(lon2);
        
        // Normalize longitude to [-180, 180]
        newLon = ((newLon + 180) % 360) - 180;
        
        return new Coordinate(newLat, newLon);
    }
}
