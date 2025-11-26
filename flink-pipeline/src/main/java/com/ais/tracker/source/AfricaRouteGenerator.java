package com.ais.tracker.source;

import com.ais.tracker.model.Waypoint;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates randomized Africa circumnavigation routes for vessels using real maritime shipping lanes.
 * Routes follow actual shipping corridors around the African continent.
 */
public class AfricaRouteGenerator implements RouteGenerator {
    
    private final double pathVariance;
    
    // Real maritime shipping lanes circumnavigating Africa (clockwise from West Africa)
    private static final double[][] AFRICA_SHIPPING_LANES = {
        {4.0, -2.0},      // Gulf of Guinea (West Africa)
        {0.0, 5.0},       // Congo Basin
        {-5.0, 12.0},     // Angola coast
        {-8.0, 13.0},     // Benguela Current
        {-15.0, 12.0},    // Namibia coast
        {-22.0, 14.0},    // South Africa approach
        {-34.0, 18.0},    // Cape of Good Hope
        {-32.0, 25.0},    // South Africa east coast
        {-28.0, 32.0},    // Durban approach
        {-20.0, 35.0},    // Mozambique Channel
        {-15.0, 40.0},    // Mozambique coast
        {-10.0, 40.0},    // Tanzania coast
        {0.0, 40.0},      // Kenya coast
        {5.0, 40.0},      // Somalia coast
        {9.0, 40.0},      // Ethiopia region (DARK ZONE - 200km radius)
        {12.0, 42.0},     // Red Sea entrance
        {15.0, 45.0},     // Red Sea
        {20.0, 40.0},     // Suez Canal approach
        {25.0, 32.0},     // Mediterranean
        {20.0, 15.0},     // North Africa coast
        {10.0, 5.0},      // West Africa return
        {5.0, 0.0}        // Gulf of Guinea return
    };
    
    public AfricaRouteGenerator(double pathVariance) {
        this.pathVariance = pathVariance;
    }
    
    @Override
    public List<Waypoint> generateRoute() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        List<Waypoint> route = new ArrayList<>();
        
        // Randomly select starting point from the shipping lanes
        int startIndex = random.nextInt(AFRICA_SHIPPING_LANES.length);
        
        // Create route by cycling through shipping lanes starting from random point
        for (int i = 0; i < AFRICA_SHIPPING_LANES.length; i++) {
            int waypointIndex = (startIndex + i) % AFRICA_SHIPPING_LANES.length;
            double[] waypoint = AFRICA_SHIPPING_LANES[waypointIndex];
            
            double lat = waypoint[0] + randomVariance(random);
            double lon = waypoint[1] + randomVariance(random);
            
            // Clamp to valid ranges
            lat = Math.max(-90, Math.min(90, lat));
            lon = Math.max(-180, Math.min(180, lon));
            
            String description = getWaypointDescription(lat, lon);
            route.add(new Waypoint(lat, lon, description));
        }
        
        return route;
    }
    
    /**
     * Get description for a waypoint based on its coordinates.
     */
    private String getWaypointDescription(double lat, double lon) {
        if (lat > 15) return "Mediterranean";
        if (lat > 5 && lon > 35) return "Red Sea";
        if (lat > 0 && lon > 35) return "East Africa";
        if (lat < -20 && lon < 30) return "South Africa";
        if (lat < -10 && lon > 30) return "Mozambique";
        if (lon < 15) return "West Africa";
        return "Africa Route";
    }
    
    /**
     * Apply randomization variance to a coordinate.
     */
    private double randomVariance(ThreadLocalRandom random) {
        return (random.nextDouble() - 0.5) * 2 * pathVariance;
    }
}
