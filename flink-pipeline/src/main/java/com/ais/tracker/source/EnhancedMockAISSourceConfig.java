package com.ais.tracker.source;

import java.io.Serializable;

/**
 * Configuration for the EnhancedMockAISSource.
 * Validates all parameters are within acceptable ranges.
 */
public class EnhancedMockAISSourceConfig implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // Vessel counts
    private int pacificVesselCount;
    private int africaVesselCount;
    
    // Timing
    private long reportIntervalMs;
    
    // Speed ranges (knots)
    private double speedRangeMin;
    private double speedRangeMax;
    
    // Dark period ranges (milliseconds)
    private long darkPeriodMinMs;
    private long darkPeriodMaxMs;
    
    // Path variance (degrees)
    private double pathVarianceDegreesSmall;  // Africa: ±0.3
    private double pathVarianceDegreesLarge;  // Pacific: ±0.5
    
    // Dark zone radii (kilometers)
    private double ethiopiaBlackoutRadiusKm;
    private double philippinesBlackoutRadiusKm;
    
    // Default constructor with sensible defaults
    public EnhancedMockAISSourceConfig() {
        this.pacificVesselCount = 100;
        this.africaVesselCount = 100;
        this.reportIntervalMs = 5000;               // 5 seconds for faster updates
        this.speedRangeMin = 3000.0;                // 10x faster for rapid visualization
        this.speedRangeMax = 12000.0;               // 10x faster for rapid visualization
        this.darkPeriodMinMs = 30 * 60 * 1000;      // 30 minutes
        this.darkPeriodMaxMs = 120 * 60 * 1000;     // 120 minutes
        this.pathVarianceDegreesSmall = 0.3;
        this.pathVarianceDegreesLarge = 0.5;
        this.ethiopiaBlackoutRadiusKm = 200.0;
        this.philippinesBlackoutRadiusKm = 200.0;
    }
    
    /**
     * Validate all configuration parameters.
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public void validate() {
        if (pacificVesselCount <= 0) {
            throw new IllegalArgumentException("pacificVesselCount must be > 0, got: " + pacificVesselCount);
        }
        if (africaVesselCount <= 0) {
            throw new IllegalArgumentException("africaVesselCount must be > 0, got: " + africaVesselCount);
        }
        if (reportIntervalMs <= 0) {
            throw new IllegalArgumentException("reportIntervalMs must be > 0, got: " + reportIntervalMs);
        }
        if (speedRangeMin <= 0) {
            throw new IllegalArgumentException("speedRangeMin must be > 0, got: " + speedRangeMin);
        }
        if (speedRangeMax <= 0) {
            throw new IllegalArgumentException("speedRangeMax must be > 0, got: " + speedRangeMax);
        }
        if (speedRangeMin >= speedRangeMax) {
            throw new IllegalArgumentException("speedRangeMin must be < speedRangeMax, got: " + 
                                             speedRangeMin + " >= " + speedRangeMax);
        }
        if (darkPeriodMinMs <= 0) {
            throw new IllegalArgumentException("darkPeriodMinMs must be > 0, got: " + darkPeriodMinMs);
        }
        if (darkPeriodMaxMs <= 0) {
            throw new IllegalArgumentException("darkPeriodMaxMs must be > 0, got: " + darkPeriodMaxMs);
        }
        if (darkPeriodMinMs >= darkPeriodMaxMs) {
            throw new IllegalArgumentException("darkPeriodMinMs must be < darkPeriodMaxMs, got: " + 
                                             darkPeriodMinMs + " >= " + darkPeriodMaxMs);
        }
        if (pathVarianceDegreesSmall <= 0) {
            throw new IllegalArgumentException("pathVarianceDegreesSmall must be > 0, got: " + pathVarianceDegreesSmall);
        }
        if (pathVarianceDegreesLarge <= 0) {
            throw new IllegalArgumentException("pathVarianceDegreesLarge must be > 0, got: " + pathVarianceDegreesLarge);
        }
        if (ethiopiaBlackoutRadiusKm <= 0) {
            throw new IllegalArgumentException("ethiopiaBlackoutRadiusKm must be > 0, got: " + ethiopiaBlackoutRadiusKm);
        }
        if (philippinesBlackoutRadiusKm <= 0) {
            throw new IllegalArgumentException("philippinesBlackoutRadiusKm must be > 0, got: " + philippinesBlackoutRadiusKm);
        }
    }
    
    // Getters and setters
    public int getPacificVesselCount() {
        return pacificVesselCount;
    }
    
    public void setPacificVesselCount(int count) {
        this.pacificVesselCount = count;
    }
    
    public int getAfricaVesselCount() {
        return africaVesselCount;
    }
    
    public void setAfricaVesselCount(int count) {
        this.africaVesselCount = count;
    }
    
    public long getReportIntervalMs() {
        return reportIntervalMs;
    }
    
    public void setReportIntervalMs(long interval) {
        this.reportIntervalMs = interval;
    }
    
    public double getSpeedRangeMin() {
        return speedRangeMin;
    }
    
    public void setSpeedRangeMin(double min) {
        this.speedRangeMin = min;
    }
    
    public double getSpeedRangeMax() {
        return speedRangeMax;
    }
    
    public void setSpeedRangeMax(double max) {
        this.speedRangeMax = max;
    }
    
    public long getDarkPeriodMinMs() {
        return darkPeriodMinMs;
    }
    
    public void setDarkPeriodMinMs(long min) {
        this.darkPeriodMinMs = min;
    }
    
    public long getDarkPeriodMaxMs() {
        return darkPeriodMaxMs;
    }
    
    public void setDarkPeriodMaxMs(long max) {
        this.darkPeriodMaxMs = max;
    }
    
    public double getPathVarianceDegreesSmall() {
        return pathVarianceDegreesSmall;
    }
    
    public void setPathVarianceDegreesSmall(double variance) {
        this.pathVarianceDegreesSmall = variance;
    }
    
    public double getPathVarianceDegreesLarge() {
        return pathVarianceDegreesLarge;
    }
    
    public void setPathVarianceDegreesLarge(double variance) {
        this.pathVarianceDegreesLarge = variance;
    }
    
    public double getEthiopiaBlackoutRadiusKm() {
        return ethiopiaBlackoutRadiusKm;
    }
    
    public void setEthiopiaBlackoutRadiusKm(double radius) {
        this.ethiopiaBlackoutRadiusKm = radius;
    }
    
    public double getPhilippinesBlackoutRadiusKm() {
        return philippinesBlackoutRadiusKm;
    }
    
    public void setPhilippinesBlackoutRadiusKm(double radius) {
        this.philippinesBlackoutRadiusKm = radius;
    }
    
    public int getTotalVesselCount() {
        return pacificVesselCount + africaVesselCount;
    }
}
