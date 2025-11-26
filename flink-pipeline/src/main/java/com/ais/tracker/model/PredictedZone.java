package com.ais.tracker.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a predicted reappearance zone for a vessel during a dark period.
 */
public class PredictedZone implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String darkPeriodId;
    private double centerLat;
    private double centerLon;
    private double radiusNauticalMiles;
    private double confidence;          // 0.0 to 1.0
    
    // Default constructor
    public PredictedZone() {
    }
    
    public PredictedZone(String darkPeriodId, double centerLat, double centerLon,
                        double radiusNauticalMiles, double confidence) {
        this.darkPeriodId = darkPeriodId;
        this.centerLat = centerLat;
        this.centerLon = centerLon;
        this.radiusNauticalMiles = radiusNauticalMiles;
        this.confidence = confidence;
    }
    
    // Getters and setters
    public String getDarkPeriodId() {
        return darkPeriodId;
    }
    
    public void setDarkPeriodId(String darkPeriodId) {
        this.darkPeriodId = darkPeriodId;
    }
    
    public double getCenterLat() {
        return centerLat;
    }
    
    public void setCenterLat(double centerLat) {
        this.centerLat = centerLat;
    }
    
    public double getCenterLon() {
        return centerLon;
    }
    
    public void setCenterLon(double centerLon) {
        this.centerLon = centerLon;
    }
    
    public double getRadiusNauticalMiles() {
        return radiusNauticalMiles;
    }
    
    public void setRadiusNauticalMiles(double radiusNauticalMiles) {
        this.radiusNauticalMiles = radiusNauticalMiles;
    }
    
    public double getConfidence() {
        return confidence;
    }
    
    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PredictedZone that = (PredictedZone) o;
        return Double.compare(that.centerLat, centerLat) == 0 &&
               Double.compare(that.centerLon, centerLon) == 0 &&
               Double.compare(that.radiusNauticalMiles, radiusNauticalMiles) == 0 &&
               Objects.equals(darkPeriodId, that.darkPeriodId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(darkPeriodId, centerLat, centerLon, radiusNauticalMiles);
    }
    
    @Override
    public String toString() {
        return "PredictedZone{" +
               "darkPeriodId='" + darkPeriodId + '\'' +
               ", center=(" + centerLat + "," + centerLon + ")" +
               ", radius=" + radiusNauticalMiles + "nm" +
               ", confidence=" + confidence +
               '}';
    }
}
