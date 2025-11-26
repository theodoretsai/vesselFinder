package com.ais.tracker.util;

import com.ais.tracker.model.DarkPeriodEvent;

/**
 * Utility class for analyzing dark periods.
 */
public class DarkPeriodAnalyzer {
    
    private static final long LONG_DURATION_THRESHOLD_MS = 6 * 60 * 60 * 1000; // 6 hours
    
    /**
     * Check if a dark period exceeds the long-duration threshold (6 hours).
     * 
     * @param startTime Start time of dark period in milliseconds
     * @param endTime End time of dark period in milliseconds
     * @return true if duration exceeds 6 hours
     */
    public static boolean isLongDuration(long startTime, long endTime) {
        long durationMs = endTime - startTime;
        return durationMs > LONG_DURATION_THRESHOLD_MS;
    }
    
    /**
     * Calculate duration in minutes.
     * 
     * @param startTime Start time in milliseconds
     * @param endTime End time in milliseconds
     * @return Duration in minutes
     */
    public static long calculateDurationMinutes(long startTime, long endTime) {
        return (endTime - startTime) / (60 * 1000);
    }
    
    /**
     * Calculate distance traveled during dark period.
     * 
     * @param startLat Start latitude
     * @param startLon Start longitude
     * @param endLat End latitude
     * @param endLon End longitude
     * @return Distance in nautical miles
     */
    public static double calculateDistance(double startLat, double startLon, double endLat, double endLon) {
        return GeoUtils.calculateDistanceNauticalMiles(startLat, startLon, endLat, endLon);
    }
}
