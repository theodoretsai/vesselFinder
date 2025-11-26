package com.ais.tracker.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Represents a suspicious pattern detected during a dark period.
 */
public class SuspiciousPattern implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    public enum PatternType {
        PROTECTED_ZONE,     // Dark period near protected marine area
        RENDEZVOUS,         // Large distance traveled during dark period
        HABITUAL,           // Frequent dark periods
        BORDER_EVASION      // Dark period near international boundary
    }
    
    private String darkPeriodId;
    private PatternType patternType;
    private double severity;            // 1.0 to 3.0
    private String description;
    private Map<String, Object> metadata;
    
    // Default constructor
    public SuspiciousPattern() {
        this.metadata = new HashMap<>();
    }
    
    public SuspiciousPattern(String darkPeriodId, PatternType patternType, 
                            double severity, String description) {
        this.darkPeriodId = darkPeriodId;
        this.patternType = patternType;
        this.severity = severity;
        this.description = description;
        this.metadata = new HashMap<>();
    }
    
    // Getters and setters
    public String getDarkPeriodId() {
        return darkPeriodId;
    }
    
    public void setDarkPeriodId(String darkPeriodId) {
        this.darkPeriodId = darkPeriodId;
    }
    
    public PatternType getPatternType() {
        return patternType;
    }
    
    public void setPatternType(PatternType patternType) {
        this.patternType = patternType;
    }
    
    public double getSeverity() {
        return severity;
    }
    
    public void setSeverity(double severity) {
        this.severity = severity;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Map<String, Object> getMetadata() {
        return metadata;
    }
    
    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }
    
    public void addMetadata(String key, Object value) {
        this.metadata.put(key, value);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SuspiciousPattern that = (SuspiciousPattern) o;
        return Double.compare(that.severity, severity) == 0 &&
               Objects.equals(darkPeriodId, that.darkPeriodId) &&
               patternType == that.patternType;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(darkPeriodId, patternType, severity);
    }
    
    @Override
    public String toString() {
        return "SuspiciousPattern{" +
               "darkPeriodId='" + darkPeriodId + '\'' +
               ", type=" + patternType +
               ", severity=" + severity +
               ", description='" + description + '\'' +
               '}';
    }
}
