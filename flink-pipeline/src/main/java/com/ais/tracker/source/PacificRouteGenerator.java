package com.ais.tracker.source;

import com.ais.tracker.model.Waypoint;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates randomized Pacific routes for vessels using real maritime shipping lanes.
 * Routes follow actual shipping corridors from Asian ports through Philippine waters.
 */
public class PacificRouteGenerator implements RouteGenerator {
    
    private final double pathVariance;
    
    // Real Asian port regions (starting points on actual shipping lanes)
    private static final double[][] ASIAN_PORTS = {
        {22.3, 114.2},   // Hong Kong/China coast
        {21.5, 109.1},   // Hainan, China
        {20.8, 106.7},   // Da Nang, Vietnam
        {10.8, 106.7},   // Ho Chi Minh City, Vietnam
        {8.7, 104.8},    // Sihanoukville, Cambodia
        {13.6, 100.9},   // Bangkok, Thailand
        {5.3, 100.3},    // Penang, Malaysia
        {1.3, 103.8},    // Singapore
        {6.9, 112.7},    // Surabaya, Indonesia
        {-6.1, 106.8}    // Jakarta, Indonesia
    };
    
    // Real shipping lane waypoints (major ocean routes)
    private static final double[][] SHIPPING_LANES = {
        {15.0, 115.0},   // Luzon Strait approach
        {14.5, 120.0},   // Luzon Strait
        {13.0, 125.0},   // Philippine Sea
        {12.0, 130.0},   // Philippines boundary (dark zone entry)
        {11.5, 135.0},   // International waters (dark zone exit)
        {10.0, 140.0},   // Pacific open waters
        {8.0, 145.0},    // Mid-Pacific
        {5.0, 150.0}     // Far Pacific
    };
    
    public PacificRouteGenerator(double pathVariance) {
        this.pathVariance = pathVariance;
    }
    
    @Override
    public List<Waypoint> generateRoute() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        List<Waypoint> route = new ArrayList<>();
        
        // Select random starting port
        double[] startPort = ASIAN_PORTS[random.nextInt(ASIAN_PORTS.length)];
        double startLat = startPort[0] + randomVariance(random);
        double startLon = startPort[1] + randomVariance(random);
        route.add(new Waypoint(startLat, startLon, "Asian Port"));
        
        // Follow real shipping lanes with randomization
        for (double[] lane : SHIPPING_LANES) {
            double laneLat = lane[0] + randomVariance(random);
            double laneLon = lane[1] + randomVariance(random);
            
            // Clamp to valid ranges
            laneLat = Math.max(-90, Math.min(90, laneLat));
            laneLon = Math.max(-180, Math.min(180, laneLon));
            
            String description = getWaypointDescription(lane);
            route.add(new Waypoint(laneLat, laneLon, description));
        }
        
        return route;
    }
    
    private String getWaypointDescription(double[] waypoint) {
        if (waypoint[1] < 115) return "Asian Waters";
        if (waypoint[1] < 125) return "Luzon Strait";
        if (waypoint[1] < 130) return "Philippine Sea";
        if (waypoint[1] < 135) return "Philippines Boundary";
        if (waypoint[1] < 140) return "International Waters";
        return "Pacific Open Waters";
    }
    
    /**
     * Apply randomization variance to a coordinate.
     */
    private double randomVariance(ThreadLocalRandom random) {
        return (random.nextDouble() - 0.5) * 2 * pathVariance;
    }
}
