package com.ais.tracker.entity;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

/**
 * Composite primary key for VesselPosition entity.
 * Combines MMSI and timestamp to uniquely identify a position report.
 */
public class VesselPositionId implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private String mmsi;
    private Instant time;
    
    public VesselPositionId() {
    }
    
    public VesselPositionId(String mmsi, Instant time) {
        this.mmsi = mmsi;
        this.time = time;
    }
    
    public String getMmsi() {
        return mmsi;
    }
    
    public void setMmsi(String mmsi) {
        this.mmsi = mmsi;
    }
    
    public Instant getTime() {
        return time;
    }
    
    public void setTime(Instant time) {
        this.time = time;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        VesselPositionId that = (VesselPositionId) o;
        return Objects.equals(mmsi, that.mmsi) && Objects.equals(time, that.time);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(mmsi, time);
    }
    
    @Override
    public String toString() {
        return "VesselPositionId{" +
               "mmsi='" + mmsi + '\'' +
               ", time=" + time +
               '}';
    }
}
