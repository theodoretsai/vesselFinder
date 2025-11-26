package com.ais.tracker.source;

import com.ais.tracker.model.PositionReport;
import org.apache.flink.streaming.api.functions.source.SourceFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Mock AIS Source that generates realistic vessel movements for testing.
 * Simulates 100 vessels with diverse types and intentional dark periods.
 */
public class MockAISSource implements SourceFunction<PositionReport> {
    
    private static final Logger LOG = LoggerFactory.getLogger(MockAISSource.class);
    
    private volatile boolean running = true;
    
    // Configuration
    private final int vesselCount;
    private final double minLat;
    private final double maxLat;
    private final double minLon;
    private final double maxLon;
    private final double darkPeriodProbability;
    
    // Vessel state
    private final List<VesselState> vessels = new ArrayList<>();
    
    // Ship types (AIS standard codes)
    private static final int[] SHIP_TYPES = {
        30, // Fishing
        70, // Cargo
        80, // Tanker
        60, // Passenger
        36, // Sailing
        37  // Pleasure craft
    };
    
    private static final String[] SHIP_TYPE_NAMES = {
        "Fishing",
        "Cargo",
        "Tanker",
        "Passenger",
        "Sailing",
        "Pleasure"
    };
    
    /**
     * Creates a Mock AIS Source with default configuration (Norway coast).
     */
    public MockAISSource() {
        this(100, 58.0, 71.0, 4.0, 31.0, 0.1);
    }
    
    /**
     * Creates a Mock AIS Source with custom configuration.
     * 
     * @param vesselCount Number of vessels to simulate
     * @param minLat Minimum latitude
     * @param maxLat Maximum latitude
     * @param minLon Minimum longitude
     * @param maxLon Maximum longitude
     * @param darkPeriodProbability Probability of going dark per hour (0.0-1.0)
     */
    public MockAISSource(int vesselCount, double minLat, double maxLat, 
                        double minLon, double maxLon, double darkPeriodProbability) {
        this.vesselCount = vesselCount;
        this.minLat = minLat;
        this.maxLat = maxLat;
        this.minLon = minLon;
        this.maxLon = maxLon;
        this.darkPeriodProbability = darkPeriodProbability;
    }
    
    @Override
    public void run(SourceContext<PositionReport> ctx) throws Exception {
        LOG.info("Starting Mock AIS Source with {} vessels", vesselCount);
        
        // Initialize vessels
        initializeVessels();
        
        long reportInterval = 10000; // 10 seconds between reports
        
        while (running) {
            long currentTime = System.currentTimeMillis();
            
            synchronized (ctx.getCheckpointLock()) {
                for (VesselState vessel : vessels) {
                    // Check if vessel should go dark or reappear
                    updateDarkStatus(vessel, currentTime);
                    
                    // Only emit position reports if vessel is not dark
                    if (!vessel.isDark) {
                        // Update vessel position
                        updateVesselPosition(vessel);
                        
                        // Create and emit position report
                        PositionReport report = new PositionReport(
                            vessel.mmsi,
                            vessel.latitude,
                            vessel.longitude,
                            vessel.speed,
                            vessel.course,
                            currentTime,
                            vessel.name,
                            vessel.shipType
                        );
                        
                        ctx.collect(report);
                    }
                }
            }
            
            // Sleep until next report interval
            Thread.sleep(reportInterval);
        }
        
        LOG.info("Mock AIS Source stopped");
    }
    
    @Override
    public void cancel() {
        running = false;
    }
    
    /**
     * Initialize vessels with random positions, speeds, and types.
     */
    private void initializeVessels() {
        Random random = new Random();
        
        for (int i = 0; i < vesselCount; i++) {
            VesselState vessel = new VesselState();
            vessel.mmsi = String.format("%09d", 200000000 + i); // MMSI format
            vessel.name = "VESSEL_" + i;
            
            // Assign ship type (ensure diversity)
            int typeIndex = i % SHIP_TYPES.length;
            vessel.shipType = SHIP_TYPES[typeIndex];
            vessel.shipTypeName = SHIP_TYPE_NAMES[typeIndex];
            
            // Random starting position within bounds
            vessel.latitude = minLat + (maxLat - minLat) * random.nextDouble();
            vessel.longitude = minLon + (maxLon - minLon) * random.nextDouble();
            
            // Random speed (0-25 knots, varies by ship type)
            vessel.speed = getRandomSpeed(vessel.shipType, random);
            
            // Random course (0-360 degrees)
            vessel.course = random.nextDouble() * 360.0;
            
            // Not dark initially
            vessel.isDark = false;
            vessel.darkStartTime = 0;
            
            vessels.add(vessel);
        }
        
        LOG.info("Initialized {} vessels with diverse types", vesselCount);
    }
    
    /**
     * Get random speed based on ship type.
     */
    private double getRandomSpeed(int shipType, Random random) {
        switch (shipType) {
            case 30: // Fishing
                return 2.0 + random.nextDouble() * 10.0; // 2-12 knots
            case 70: // Cargo
                return 8.0 + random.nextDouble() * 12.0; // 8-20 knots
            case 80: // Tanker
                return 6.0 + random.nextDouble() * 10.0; // 6-16 knots
            case 60: // Passenger
                return 15.0 + random.nextDouble() * 10.0; // 15-25 knots
            default:
                return 5.0 + random.nextDouble() * 15.0; // 5-20 knots
        }
    }
    
    /**
     * Update vessel's dark status (going dark or reappearing).
     */
    private void updateDarkStatus(VesselState vessel, long currentTime) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        
        if (vessel.isDark) {
            // Check if vessel should reappear (after 30 minutes to 4 hours)
            long darkDuration = currentTime - vessel.darkStartTime;
            long minDarkTime = 30 * 60 * 1000; // 30 minutes
            long maxDarkTime = 4 * 60 * 60 * 1000; // 4 hours
            
            if (darkDuration > minDarkTime) {
                // Probability increases with time
                double reappearProb = (darkDuration - minDarkTime) / (double)(maxDarkTime - minDarkTime);
                reappearProb = Math.min(reappearProb, 0.95); // Cap at 95%
                
                if (random.nextDouble() < reappearProb * 0.01) { // Check every 10 seconds
                    vessel.isDark = false;
                    LOG.debug("Vessel {} reappeared after {} minutes", 
                             vessel.mmsi, darkDuration / (60 * 1000));
                }
            }
        } else {
            // Check if vessel should go dark
            // Probability per 10-second interval = darkPeriodProbability / 360 (hourly to 10-sec)
            double intervalProb = darkPeriodProbability / 360.0;
            
            if (random.nextDouble() < intervalProb) {
                vessel.isDark = true;
                vessel.darkStartTime = currentTime;
                LOG.debug("Vessel {} went dark", vessel.mmsi);
            }
        }
    }
    
    /**
     * Update vessel position based on speed and course.
     */
    private void updateVesselPosition(VesselState vessel) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        
        // Vary speed slightly (±10%)
        double speedVariation = 1.0 + (random.nextDouble() - 0.5) * 0.2;
        double actualSpeed = vessel.speed * speedVariation;
        
        // Vary course slightly (±15 degrees)
        double courseVariation = (random.nextDouble() - 0.5) * 30.0;
        double actualCourse = vessel.course + courseVariation;
        
        // Update course occasionally (10% chance)
        if (random.nextDouble() < 0.1) {
            vessel.course = (vessel.course + (random.nextDouble() - 0.5) * 60.0) % 360.0;
            if (vessel.course < 0) vessel.course += 360.0;
        }
        
        // Calculate new position (10 seconds of travel)
        // Distance = speed (knots) * time (hours) * 1 nautical mile
        // 10 seconds = 10/3600 hours
        double distanceNM = actualSpeed * (10.0 / 3600.0);
        
        // Convert to degrees (approximate: 1 NM ≈ 1/60 degree)
        double distanceDeg = distanceNM / 60.0;
        
        // Update position based on course
        double courseRad = Math.toRadians(actualCourse);
        vessel.latitude += distanceDeg * Math.cos(courseRad);
        vessel.longitude += distanceDeg * Math.sin(courseRad) / Math.cos(Math.toRadians(vessel.latitude));
        
        // Bounce off boundaries
        if (vessel.latitude < minLat || vessel.latitude > maxLat) {
            vessel.course = (180.0 - vessel.course) % 360.0;
            if (vessel.course < 0) vessel.course += 360.0;
            vessel.latitude = Math.max(minLat, Math.min(maxLat, vessel.latitude));
        }
        
        if (vessel.longitude < minLon || vessel.longitude > maxLon) {
            vessel.course = (360.0 - vessel.course) % 360.0;
            vessel.longitude = Math.max(minLon, Math.min(maxLon, vessel.longitude));
        }
    }
    
    /**
     * Internal class to track vessel state.
     */
    private static class VesselState {
        String mmsi;
        String name;
        int shipType;
        String shipTypeName;
        double latitude;
        double longitude;
        double speed;
        double course;
        boolean isDark;
        long darkStartTime;
    }
}
