package com.ais.tracker.source;

import com.ais.tracker.model.Waypoint;
import java.util.List;

/**
 * Interface for generating vessel routes.
 */
public interface RouteGenerator {
    
    /**
     * Generate a list of waypoints representing a vessel route.
     * @return List of waypoints in order
     */
    List<Waypoint> generateRoute();
}
