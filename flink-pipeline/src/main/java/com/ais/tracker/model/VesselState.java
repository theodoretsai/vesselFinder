package com.ais.tracker.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the internal state of a simulated vessel.
 */
public class VesselState implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String mmsi;
    private String vesselName;
    private int shipType;
    
    // Route information
    private List<Waypoint> route;
    private int currentWaypointIndex;
    
    // Position and movement
    private double currentLatitude;
    private double currentLongitude;
    private double currentSpeed;      // knots
    private double currentCourse;     // degrees (0-360)
    
    // Dark period state
    private boolean darkPeriodActive;
    private long darkPeriodRemaining; // milliseconds
    private Coordinate lastKnownPosition;
    
    // Timing
    private long lastReportTime;
    private long routeStartTime;
    
    public VesselState() {
        this.route = new ArrayList<>();
        this.currentWaypointIndex = 0;
        this.darkPeriodActive = false;
        this.darkPeriodRemaining = 0;
        this.lastReportTime = System.currentTimeMillis();
        this.routeStartTime = System.currentTimeMillis();
    }
    
    // Getters and setters
    public String getMmsi() {
        return mmsi;
    }
    
    public void setMmsi(String mmsi) {
        this.mmsi = mmsi;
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
    
    public List<Waypoint> getRoute() {
        return route;
    }
    
    public void setRoute(List<Waypoint> route) {
        this.route = route != null ? route : new ArrayList<>();
    }
    
    public int getCurrentWaypointIndex() {
        return currentWaypointIndex;
    }
    
    public void setCurrentWaypointIndex(int index) {
        this.currentWaypointIndex = index;
    }
    
    public double getCurrentLatitude() {
        return currentLatitude;
    }
    
    public void setCurrentLatitude(double latitude) {
        this.currentLatitude = latitude;
    }
    
    public double getCurrentLongitude() {
        return currentLongitude;
    }
    
    public void setCurrentLongitude(double longitude) {
        this.currentLongitude = longitude;
    }
    
    public double getCurrentSpeed() {
        return currentSpeed;
    }
    
    public void setCurrentSpeed(double speed) {
        this.currentSpeed = speed;
    }
    
    public double getCurrentCourse() {
        return currentCourse;
    }
    
    public void setCurrentCourse(double course) {
        this.currentCourse = course % 360.0;
        if (this.currentCourse < 0) {
            this.currentCourse += 360.0;
        }
    }
    
    public boolean isDarkPeriodActive() {
        return darkPeriodActive;
    }
    
    public void setDarkPeriodActive(boolean active) {
        this.darkPeriodActive = active;
    }
    
    public long getDarkPeriodRemaining() {
        return darkPeriodRemaining;
    }
    
    public void setDarkPeriodRemaining(long remaining) {
        this.darkPeriodRemaining = Math.max(0, remaining);
    }
    
    public Coordinate getLastKnownPosition() {
        return lastKnownPosition;
    }
    
    public void setLastKnownPosition(Coordinate position) {
        this.lastKnownPosition = position;
    }
    
    public long getLastReportTime() {
        return lastReportTime;
    }
    
    public void setLastReportTime(long time) {
        this.lastReportTime = time;
    }
    
    public long getRouteStartTime() {
        return routeStartTime;
    }
    
    public void setRouteStartTime(long time) {
        this.routeStartTime = time;
    }
    
    /**
     * Get the current waypoint the vessel is heading toward.
     */
    public Waypoint getCurrentWaypoint() {
        if (route == null || route.isEmpty() || currentWaypointIndex >= route.size()) {
            return null;
        }
        return route.get(currentWaypointIndex);
    }
    
    /**
     * Get the next waypoint after the current one.
     */
    public Waypoint getNextWaypoint() {
        if (route == null || route.isEmpty() || currentWaypointIndex + 1 >= route.size()) {
            return null;
        }
        return route.get(currentWaypointIndex + 1);
    }
    
    /**
     * Advance to the next waypoint in the route.
     */
    public void advanceToNextWaypoint() {
        if (route != null && !route.isEmpty()) {
            currentWaypointIndex = (currentWaypointIndex + 1) % route.size();
        }
    }
    
    /**
     * Reset vessel to start of route.
     */
    public void resetRoute() {
        currentWaypointIndex = 0;
        routeStartTime = System.currentTimeMillis();
    }
    
    /**
     * Get current position as a Coordinate.
     */
    public Coordinate getCurrentPosition() {
        return new Coordinate(currentLatitude, currentLongitude);
    }
    
    /**
     * Update current position from a coordinate.
     */
    public void setCurrentPosition(Coordinate coord) {
        this.currentLatitude = coord.getLatitude();
        this.currentLongitude = coord.getLongitude();
    }
}
