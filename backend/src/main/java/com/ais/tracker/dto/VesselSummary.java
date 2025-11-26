package com.ais.tracker.dto;

import java.time.LocalDateTime;

/**
 * DTO representing a vessel summary with calculated speed and course.
 * Speed and course are calculated from the last two position reports.
 */
public class VesselSummary {
    
    private String mmsi;
    private String name;
    private String type;
    private Double latitude;
    private Double longitude;
    private Double calculatedSpeed; // knots, calculated from last two positions
    private Double calculatedCourse; // degrees, calculated from last two positions
    private LocalDateTime lastSeen;
    private Integer shipType;
    
    public VesselSummary() {
    }
    
    public VesselSummary(String mmsi, String name, String type, Double latitude, Double longitude,
                        Double calculatedSpeed, Double calculatedCourse, LocalDateTime lastSeen, Integer shipType) {
        this.mmsi = mmsi;
        this.name = name;
        this.type = type;
        this.latitude = latitude;
        this.longitude = longitude;
        this.calculatedSpeed = calculatedSpeed;
        this.calculatedCourse = calculatedCourse;
        this.lastSeen = lastSeen;
        this.shipType = shipType;
    }
    
    // Getters and setters
    
    public String getMmsi() {
        return mmsi;
    }
    
    public void setMmsi(String mmsi) {
        this.mmsi = mmsi;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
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
    
    public Double getCalculatedSpeed() {
        return calculatedSpeed;
    }
    
    public void setCalculatedSpeed(Double calculatedSpeed) {
        this.calculatedSpeed = calculatedSpeed;
    }
    
    public Double getCalculatedCourse() {
        return calculatedCourse;
    }
    
    public void setCalculatedCourse(Double calculatedCourse) {
        this.calculatedCourse = calculatedCourse;
    }
    
    public LocalDateTime getLastSeen() {
        return lastSeen;
    }
    
    public void setLastSeen(LocalDateTime lastSeen) {
        this.lastSeen = lastSeen;
    }
    
    public Integer getShipType() {
        return shipType;
    }
    
    public void setShipType(Integer shipType) {
        this.shipType = shipType;
    }
}
