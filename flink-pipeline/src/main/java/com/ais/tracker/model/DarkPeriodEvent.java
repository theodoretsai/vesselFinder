package com.ais.tracker.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a dark period event - when a vessel stops or resumes AIS transmission.
 */
public class DarkPeriodEvent implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    public enum Type {
        START,  // Vessel went dark
        END     // Vessel reappeared
    }
    
    private String darkPeriodId;            // Unique identifier for this dark period
    private String mmsi;                    // Vessel MMSI
    private Type type;                      // START or END
    private long timestamp;                 // When the event occurred
    private double latitude;                // Location latitude
    private double longitude;               // Location longitude
    private PositionReport lastKnownPosition; // For START events
    
    // Default constructor
    public DarkPeriodEvent() {
    }
    
    public DarkPeriodEvent(String darkPeriodId, String mmsi, Type type, 
                          long timestamp, double latitude, double longitude) {
        this.darkPeriodId = darkPeriodId;
        this.mmsi = mmsi;
        this.type = type;
        this.timestamp = timestamp;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    
    /**
     * Creates a START event for a dark period.
     */
    public static DarkPeriodEvent createStart(String mmsi, PositionReport lastPosition) {
        DarkPeriodEvent event = new DarkPeriodEvent();
        event.darkPeriodId = UUID.randomUUID().toString();
        event.mmsi = mmsi;
        event.type = Type.START;
        event.timestamp = System.currentTimeMillis();
        event.latitude = lastPosition.getLatitude();
        event.longitude = lastPosition.getLongitude();
        event.lastKnownPosition = lastPosition;
        return event;
    }
    
    /**
     * Creates an END event for a dark period.
     */
    public static DarkPeriodEvent createEnd(String darkPeriodId, String mmsi, 
                                           PositionReport reappearancePosition) {
        DarkPeriodEvent event = new DarkPeriodEvent();
        event.darkPeriodId = darkPeriodId;
        event.mmsi = mmsi;
        event.type = Type.END;
        event.timestamp = reappearancePosition.getTimestamp();
        event.latitude = reappearancePosition.getLatitude();
        event.longitude = reappearancePosition.getLongitude();
        return event;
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
    
    public Type getType() {
        return type;
    }
    
    public void setType(Type type) {
        this.type = type;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }
    
    public double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    
    public PositionReport getLastKnownPosition() {
        return lastKnownPosition;
    }
    
    public void setLastKnownPosition(PositionReport lastKnownPosition) {
        this.lastKnownPosition = lastKnownPosition;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DarkPeriodEvent that = (DarkPeriodEvent) o;
        return timestamp == that.timestamp &&
               Double.compare(that.latitude, latitude) == 0 &&
               Double.compare(that.longitude, longitude) == 0 &&
               Objects.equals(darkPeriodId, that.darkPeriodId) &&
               Objects.equals(mmsi, that.mmsi) &&
               type == that.type;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(darkPeriodId, mmsi, type, timestamp, latitude, longitude);
    }
    
    @Override
    public String toString() {
        return "DarkPeriodEvent{" +
               "id='" + darkPeriodId + '\'' +
               ", mmsi='" + mmsi + '\'' +
               ", type=" + type +
               ", timestamp=" + timestamp +
               ", lat=" + latitude +
               ", lon=" + longitude +
               '}';
    }
}
