package com.ais.tracker.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a waypoint along a vessel's route.
 */
public class Waypoint implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private double latitude;
    private double longitude;
    private String description;
    
    public Waypoint() {
    }
    
    public Waypoint(double latitude, double longitude) {
        this(latitude, longitude, "");
    }
    
    public Waypoint(double latitude, double longitude, String description) {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90, got: " + latitude);
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180, got: " + longitude);
        }
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description != null ? description : "";
    }
    
    public double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(double latitude) {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90, got: " + latitude);
        }
        this.latitude = latitude;
    }
    
    public double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(double longitude) {
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180, got: " + longitude);
        }
        this.longitude = longitude;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }
    
    public Coordinate toCoordinate() {
        return new Coordinate(latitude, longitude);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Waypoint waypoint = (Waypoint) o;
        return Double.compare(waypoint.latitude, latitude) == 0 &&
               Double.compare(waypoint.longitude, longitude) == 0 &&
               Objects.equals(description, waypoint.description);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(latitude, longitude, description);
    }
    
    @Override
    public String toString() {
        return String.format("Waypoint{lat=%.4f, lon=%.4f, desc='%s'}", latitude, longitude, description);
    }
}
