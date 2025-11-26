package com.ais.tracker.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Map;

/**
 * DTO representing a vessel's position at a specific time.
 * Used for querying position data from Druid.
 */
public class VesselPosition {
    
    private String mmsi;
    private Double latitude;
    private Double longitude;
    private Double speed;
    private Double course;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;
    
    private String vesselName;
    private Integer shipType;
    
    public VesselPosition() {
    }
    
    public VesselPosition(String mmsi, Double latitude, Double longitude, 
                         Double speed, Double course, LocalDateTime timestamp,
                         String vesselName, Integer shipType) {
        this.mmsi = mmsi;
        this.latitude = latitude;
        this.longitude = longitude;
        this.speed = speed;
        this.course = course;
        this.timestamp = timestamp;
        this.vesselName = vesselName;
        this.shipType = shipType;
    }
    
    /**
     * Create VesselPosition from Druid query result map.
     * Handles null values gracefully.
     * 
     * @param druidResult Map from Druid query result
     * @return VesselPosition instance
     */
    public static VesselPosition fromDruidResult(Map<String, Object> druidResult) {
        if (druidResult == null) {
            return null;
        }
        
        VesselPosition position = new VesselPosition();
        
        // MMSI
        position.setMmsi(getStringValue(druidResult, "mmsi"));
        
        // Coordinates
        position.setLatitude(getDoubleValue(druidResult, "latitude"));
        position.setLongitude(getDoubleValue(druidResult, "longitude"));
        
        // Speed and course
        position.setSpeed(getDoubleValue(druidResult, "speedOverGround"));
        position.setCourse(getDoubleValue(druidResult, "courseOverGround"));
        
        // Timestamp - Druid returns ISO string or timestamp
        Object timeObj = druidResult.get("__time");
        if (timeObj != null) {
            if (timeObj instanceof String) {
                position.setTimestamp(LocalDateTime.parse((String) timeObj));
            } else if (timeObj instanceof Number) {
                long millis = ((Number) timeObj).longValue();
                position.setTimestamp(LocalDateTime.ofInstant(
                    java.time.Instant.ofEpochMilli(millis),
                    ZoneId.systemDefault()
                ));
            }
        }
        
        // Vessel metadata
        position.setVesselName(getStringValue(druidResult, "vesselName"));
        position.setShipType(getIntegerValue(druidResult, "shipType"));
        
        return position;
    }
    
    private static String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
    
    private static Double getDoubleValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    private static Integer getIntegerValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    // Getters and setters
    
    public String getMmsi() {
        return mmsi;
    }
    
    public void setMmsi(String mmsi) {
        this.mmsi = mmsi;
    }
    
    public Double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    
    public Double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    
    public Double getSpeed() {
        return speed;
    }
    
    public void setSpeed(Double speed) {
        this.speed = speed;
    }
    
    public Double getCourse() {
        return course;
    }
    
    public void setCourse(Double course) {
        this.course = course;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getVesselName() {
        return vesselName;
    }
    
    public void setVesselName(String vesselName) {
        this.vesselName = vesselName;
    }
    
    public Integer getShipType() {
        return shipType;
    }
    
    public void setShipType(Integer shipType) {
        this.shipType = shipType;
    }
    
    @Override
    public String toString() {
        return "VesselPosition{" +
               "mmsi='" + mmsi + '\'' +
               ", lat=" + latitude +
               ", lon=" + longitude +
               ", speed=" + speed +
               ", course=" + course +
               ", timestamp=" + timestamp +
               ", vessel='" + vesselName + '\'' +
               ", type=" + shipType +
               '}';
    }
}
