package com.ais.tracker.entity;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * JPA Entity representing a vessel position stored in TimescaleDB.
 * Maps to the vessel_positions hypertable.
 */
@Entity
@Table(name = "vessel_positions")
@IdClass(VesselPositionId.class)
public class VesselPosition {
    
    @Id
    @Column(name = "time", nullable = false)
    private Instant time;
    
    @Id
    @Column(name = "mmsi", nullable = false, length = 20)
    private String mmsi;
    
    @Column(name = "latitude", nullable = false)
    private Double latitude;
    
    @Column(name = "longitude", nullable = false)
    private Double longitude;
    
    @Column(name = "speed_over_ground")
    private Double speedOverGround;
    
    @Column(name = "course_over_ground")
    private Double courseOverGround;
    
    @Column(name = "vessel_name", length = 255)
    private String vesselName;
    
    @Column(name = "ship_type")
    private Integer shipType;
    
    @Column(name = "valid")
    private Boolean valid = true;
    
    public VesselPosition() {
    }
    
    public VesselPosition(Instant time, String mmsi, Double latitude, Double longitude) {
        this.time = time;
        this.mmsi = mmsi;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    
    // Getters and setters
    
    public Instant getTime() {
        return time;
    }
    
    public void setTime(Instant time) {
        this.time = time;
    }
    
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
    
    public Double getSpeedOverGround() {
        return speedOverGround;
    }
    
    public void setSpeedOverGround(Double speedOverGround) {
        this.speedOverGround = speedOverGround;
    }
    
    public Double getCourseOverGround() {
        return courseOverGround;
    }
    
    public void setCourseOverGround(Double courseOverGround) {
        this.courseOverGround = courseOverGround;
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
    
    public Boolean getValid() {
        return valid;
    }
    
    public void setValid(Boolean valid) {
        this.valid = valid;
    }
    
    @Override
    public String toString() {
        return "VesselPosition{" +
               "time=" + time +
               ", mmsi='" + mmsi + '\'' +
               ", latitude=" + latitude +
               ", longitude=" + longitude +
               ", speedOverGround=" + speedOverGround +
               ", courseOverGround=" + courseOverGround +
               ", vesselName='" + vesselName + '\'' +
               ", shipType=" + shipType +
               ", valid=" + valid +
               '}';
    }
}
