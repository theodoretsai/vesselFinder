package com.ais.tracker.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Represents a dark period with calculated risk score and detected patterns.
 * This is the output model sent to Kafka for storage in Druid.
 */
public class ScoredDarkPeriod implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String darkPeriodId;
    private String mmsi;
    private long startTime;
    private long endTime;
    private double startLat;
    private double startLon;
    private double endLat;
    private double endLon;
    private long durationMinutes;
    private double distanceNauticalMiles;
    private int riskScore;
    private List<String> patternTypes;
    private Map<String, Object> metadata;
    
    // Default constructor
    public ScoredDarkPeriod() {
        this.patternTypes = new ArrayList<>();
        this.metadata = new HashMap<>();
    }
    
    public ScoredDarkPeriod(String darkPeriodId, String mmsi, long startTime, long endTime,
                           double startLat, double startLon, double endLat, double endLon,
                           long durationMinutes, double distanceNauticalMiles, int riskScore) {
        this.darkPeriodId = darkPeriodId;
        this.mmsi = mmsi;
        this.startTime = startTime;
        this.endTime = endTime;
        this.startLat = startLat;
        this.startLon = startLon;
        this.endLat = endLat;
        this.endLon = endLon;
        this.durationMinutes = durationMinutes;
        this.distanceNauticalMiles = distanceNauticalMiles;
        this.riskScore = riskScore;
        this.patternTypes = new ArrayList<>();
        this.metadata = new HashMap<>();
    }
    
    // Getters and setters
    public String getDarkPeriodId() {
        return darkPeriodId;
    }
    
    public void setDarkPeriodId(String darkPeriodId) {
        this.darkPeriodId = darkPeriodId;
    }
    
    public String getMmsi() {
        return mmsi;
    }
    
    public void setMmsi(String mmsi) {
        this.mmsi = mmsi;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }
    
    public long getEndTime() {
        return endTime;
    }
    
    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }
    
    public double getStartLat() {
        return startLat;
    }
    
    public void setStartLat(double startLat) {
        this.startLat = startLat;
    }
    
    public double getStartLon() {
        return startLon;
    }
    
    public void setStartLon(double startLon) {
        this.startLon = startLon;
    }
    
    public double getEndLat() {
        return endLat;
    }
    
    public void setEndLat(double endLat) {
        this.endLat = endLat;
    }
    
    public double getEndLon() {
        return endLon;
    }
    
    public void setEndLon(double endLon) {
        this.endLon = endLon;
    }
    
    public long getDurationMinutes() {
        return durationMinutes;
    }
    
    public void setDurationMinutes(long durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
    
    public double getDistanceNauticalMiles() {
        return distanceNauticalMiles;
    }
    
    public void setDistanceNauticalMiles(double distanceNauticalMiles) {
        this.distanceNauticalMiles = distanceNauticalMiles;
    }
    
    public int getRiskScore() {
        return riskScore;
    }
    
    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }
    
    public List<String> getPatternTypes() {
        return patternTypes;
    }
    
    public void setPatternTypes(List<String> patternTypes) {
        this.patternTypes = patternTypes;
    }
    
    public void addPatternType(String patternType) {
        this.patternTypes.add(patternType);
    }
    
    public Map<String, Object> getMetadata() {
        return metadata;
    }
    
    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ScoredDarkPeriod that = (ScoredDarkPeriod) o;
        return Objects.equals(darkPeriodId, that.darkPeriodId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(darkPeriodId);
    }
    
    @Override
    public String toString() {
        return "ScoredDarkPeriod{" +
               "id='" + darkPeriodId + '\'' +
               ", mmsi='" + mmsi + '\'' +
               ", duration=" + durationMinutes + "min" +
               ", distance=" + distanceNauticalMiles + "nm" +
               ", riskScore=" + riskScore +
               ", patterns=" + patternTypes +
               '}';
    }
}
