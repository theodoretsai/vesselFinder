package com.ais.tracker.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents an AIS position report from a vessel.
 * This is the primary input data model for the Flink pipeline.
 */
public class PositionReport implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String mmsi;                    // Maritime Mobile Service Identity (9 digits)
    private double latitude;                // Latitude in degrees (-90 to 90)
    private double longitude;               // Longitude in degrees (-180 to 180)
    private double speedOverGround;         // Speed in knots
    private double courseOverGround;        // Course in degrees (0-360)
    private long timestamp;                 // Unix timestamp in milliseconds
    private String vesselName;              // Vessel name (optional)
    private int shipType;                   // AIS ship type code
    
    // Default constructor required for Flink serialization
    public PositionReport() {
    }
    
    public PositionReport(String mmsi, double latitude, double longitude, 
                         double speedOverGround, double courseOverGround, 
                         long timestamp, String vesselName, int shipType) {
        this.mmsi = mmsi;
        this.latitude = latitude;
        this.longitude = longitude;
        this.speedOverGround = speedOverGround;
        this.courseOverGround = courseOverGround;
        this.timestamp = timestamp;
        this.vesselName = vesselName;
        this.shipType = shipType;
    }
    
    // Getters and setters
    public String getMmsi() {
        return mmsi;
    }
    
    public void setMmsi(String mmsi) {
        this.mmsi = mmsi;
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
    
    public double getSpeedOverGround() {
        return speedOverGround;
    }
    
    public void setSpeedOverGround(double speedOverGround) {
        this.speedOverGround = speedOverGround;
    }
    
    public double getCourseOverGround() {
        return courseOverGround;
    }
    
    public void setCourseOverGround(double courseOverGround) {
        this.courseOverGround = courseOverGround;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getVesselName() {
        return vesselName;
    }
    
    public void setVesselName(String vesselName) {
        this.vesselName = vesselName;
    }
    
    public int getShipType() {
        return shipType;
    }
    
    public void setShipType(int shipType) {
        this.shipType = shipType;
    }
    
    /**
     * Validates if this position report has valid coordinates and MMSI.
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        return mmsi != null && mmsi.length() == 9 &&
               latitude >= -90 && latitude <= 90 &&
               longitude >= -180 && longitude <= 180;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PositionReport that = (PositionReport) o;
        return Double.compare(that.latitude, latitude) == 0 &&
               Double.compare(that.longitude, longitude) == 0 &&
               Double.compare(that.speedOverGround, speedOverGround) == 0 &&
               Double.compare(that.courseOverGround, courseOverGround) == 0 &&
               timestamp == that.timestamp &&
               shipType == that.shipType &&
               Objects.equals(mmsi, that.mmsi) &&
               Objects.equals(vesselName, that.vesselName);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(mmsi, latitude, longitude, speedOverGround, 
                          courseOverGround, timestamp, vesselName, shipType);
    }
    
    @Override
    public String toString() {
        return "PositionReport{" +
               "mmsi='" + mmsi + '\'' +
               ", lat=" + latitude +
               ", lon=" + longitude +
               ", speed=" + speedOverGround +
               ", course=" + courseOverGround +
               ", timestamp=" + timestamp +
               ", vessel='" + vesselName + '\'' +
               ", type=" + shipType +
               '}';
    }
}
