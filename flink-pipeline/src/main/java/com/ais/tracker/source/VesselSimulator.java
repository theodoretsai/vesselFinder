package com.ais.tracker.source;

import com.ais.tracker.model.Coordinate;
import com.ais.tracker.model.PositionReport;
import com.ais.tracker.model.VesselState;
import com.ais.tracker.model.Waypoint;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulates individual vessel behavior including position updates,
 * waypoint progression, and dark period management.
 */
public class VesselSimulator {
    
    private final VesselState state;
    private final DarkPeriodManager darkPeriodManager;
    private final double speedRangeMin;
    private final double speedRangeMax;
    
    private long lastUpdateTime;
    
    public VesselSimulator(VesselState state, DarkPeriodManager darkPeriodManager,
                          double speedRangeMin, double speedRangeMax) {
        this.state = state;
        this.darkPeriodManager = darkPeriodManager;
        this.speedRangeMin = speedRangeMin;
        this.speedRangeMax = speedRangeMax;
        this.lastUpdateTime = System.currentTimeMillis();
    }
    
    /**
     * Update vessel position based on elapsed time and current waypoint.
     * Handles waypoint progression, dark period management, and route restart.
     */
    public void updatePosition() {
        long currentTime = System.currentTimeMillis();
        long elapsedMs = currentTime - lastUpdateTime;
        lastUpdateTime = currentTime;
        
        // Update dark period if active
        if (state.isDarkPeriodActive()) {
            state.setDarkPeriodRemaining(state.getDarkPeriodRemaining() - elapsedMs);
            
            if (state.getDarkPeriodRemaining() <= 0) {
                // Dark period ended, reappear
                boolean isPhilippinesZone = state.getLastKnownPosition() != null &&
                    darkPeriodManager.isInPhilippinesDarkZone(
                        state.getLastKnownPosition().getLatitude(),
                        state.getLastKnownPosition().getLongitude());
                
                Coordinate reappearance = darkPeriodManager.generateReappearanceLocation(
                    state.getLastKnownPosition(), isPhilippinesZone);
                
                state.setCurrentPosition(reappearance);
                state.setDarkPeriodActive(false);
            }
            return; // Don't update position while dark
        }
        
        // Check if entering dark zone
        if (darkPeriodManager.isInDarkZone(state.getCurrentLatitude(), state.getCurrentLongitude())) {
            state.setLastKnownPosition(state.getCurrentPosition());
            state.setDarkPeriodActive(true);
            state.setDarkPeriodRemaining(darkPeriodManager.generateDarkPeriodDuration());
            return;
        }
        
        // Get current and next waypoints
        Waypoint currentWaypoint = state.getCurrentWaypoint();
        if (currentWaypoint == null || state.getRoute().isEmpty()) {
            return;
        }
        
        Coordinate currentPos = state.getCurrentPosition();
        
        // Calculate distance traveled in this interval
        double distanceTraveled = PathInterpolator.calculateDistanceTraveled(
            state.getCurrentSpeed(), elapsedMs);
        
        // Calculate progress toward current waypoint
        double progress = PathInterpolator.calculateProgress(currentPos, currentWaypoint, distanceTraveled);
        
        // Clamp progress to valid range
        progress = Math.max(0.0, Math.min(1.0, progress));
        
        // Update position via interpolation
        Coordinate newPos = PathInterpolator.interpolatePosition(currentPos, currentWaypoint, progress);
        state.setCurrentPosition(newPos);
        
        // Update course toward waypoint
        double course = PathInterpolator.calculateCourse(newPos, currentWaypoint);
        state.setCurrentCourse(course);
        
        // Check if reached waypoint
        if (progress >= 1.0) {
            state.advanceToNextWaypoint();
            
            // If we've cycled back to start, restart with new randomization
            if (state.getCurrentWaypointIndex() == 0) {
                restartRoute();
            }
        }
        
        // Vary speed slightly
        varySpeed();
    }
    
    /**
     * Vary vessel speed slightly (±10%) for realism.
     */
    private void varySpeed() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double speedVariation = 1.0 + (random.nextDouble() - 0.5) * 0.2;
        double newSpeed = state.getCurrentSpeed() * speedVariation;
        
        // Clamp to configured range
        newSpeed = Math.max(speedRangeMin, Math.min(speedRangeMax, newSpeed));
        state.setCurrentSpeed(newSpeed);
    }
    
    /**
     * Restart the vessel's route with new randomization.
     */
    private void restartRoute() {
        state.resetRoute();
        
        // Regenerate route with new randomization
        RouteGenerator generator = state.getRoute().isEmpty() ? null :
            (state.getRoute().get(0).getDescription().contains("Pacific") ?
                new PacificRouteGenerator(0.5) :
                new AfricaRouteGenerator(0.3));
        
        if (generator != null) {
            state.setRoute(generator.generateRoute());
        }
    }
    
    /**
     * Generate a position report for the current vessel state.
     * Returns null if vessel is in dark period.
     */
    public PositionReport getCurrentReport() {
        if (state.isDarkPeriodActive()) {
            return null;
        }
        
        return new PositionReport(
            state.getMmsi(),
            state.getCurrentLatitude(),
            state.getCurrentLongitude(),
            state.getCurrentSpeed(),
            state.getCurrentCourse(),
            System.currentTimeMillis(),
            state.getVesselName(),
            state.getShipType()
        );
    }
    
    /**
     * Check if vessel is currently in a dark period.
     */
    public boolean isInDarkPeriod() {
        return state.isDarkPeriodActive();
    }
    
    /**
     * Get the vessel state.
     */
    public VesselState getState() {
        return state;
    }
}
