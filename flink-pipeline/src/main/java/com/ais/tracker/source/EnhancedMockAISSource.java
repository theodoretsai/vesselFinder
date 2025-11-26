package com.ais.tracker.source;

import com.ais.tracker.model.PositionReport;
import com.ais.tracker.model.VesselState;
import org.apache.flink.streaming.api.functions.source.SourceFunction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Enhanced Mock AIS Source that generates realistic vessel movements for testing.
 * Simulates 100 vessels in the Pacific Ocean and 100 vessels circumnavigating Africa.
 * Each vessel follows a unique randomized path with intentional dark periods.
 */
public class EnhancedMockAISSource implements SourceFunction<PositionReport> {
    
    private static final Logger LOG = LoggerFactory.getLogger(EnhancedMockAISSource.class);
    
    private volatile boolean running = true;
    private final EnhancedMockAISSourceConfig config;
    private final List<VesselSimulator> simulators = new ArrayList<>();
    private DarkPeriodManager darkPeriodManager;
    
    // Ship types for variety
    private static final int[] SHIP_TYPES = {30, 70, 80, 60, 36, 37};
    private static final String[] SHIP_TYPE_NAMES = {"Fishing", "Cargo", "Tanker", "Passenger", "Sailing", "Pleasure"};
    
    public EnhancedMockAISSource() {
        this(new EnhancedMockAISSourceConfig());
    }
    
    public EnhancedMockAISSource(EnhancedMockAISSourceConfig config) {
        this.config = config;
        config.validate();
    }
    
    @Override
    public void run(SourceContext<PositionReport> ctx) throws Exception {
        LOG.info("Starting Enhanced Mock AIS Source with {} total vessels", config.getTotalVesselCount());
        
        // Initialize dark period manager
        darkPeriodManager = new DarkPeriodManager(
            config.getEthiopiaBlackoutRadiusKm(),
            config.getPhilippinesBlackoutRadiusKm(),
            config.getDarkPeriodMinMs(),
            config.getDarkPeriodMaxMs()
        );
        
        // Initialize all vessel simulators
        initializeVessels();
        
        long lastReportTime = System.currentTimeMillis();
        
        while (running) {
            long currentTime = System.currentTimeMillis();
            long elapsedSinceLastReport = currentTime - lastReportTime;
            
            // Update all vessels and emit reports
            if (elapsedSinceLastReport >= config.getReportIntervalMs()) {
                synchronized (ctx.getCheckpointLock()) {
                    for (VesselSimulator simulator : simulators) {
                        // Update vessel position
                        simulator.updatePosition();
                        
                        // Emit position report if not in dark period
                        PositionReport report = simulator.getCurrentReport();
                        if (report != null) {
                            ctx.collect(report);
                        }
                    }
                }
                lastReportTime = currentTime;
                
                // Sleep for the report interval to avoid busy-waiting
                Thread.sleep(config.getReportIntervalMs());
            } else {
                // Sleep until next report time
                long timeUntilNextReport = config.getReportIntervalMs() - elapsedSinceLastReport;
                Thread.sleep(Math.min(timeUntilNextReport, 1000));
            }
        }
        
        LOG.info("Enhanced Mock AIS Source stopped");
    }
    
    @Override
    public void cancel() {
        running = false;
    }
    
    /**
     * Initialize all vessel simulators with randomized routes.
     */
    private void initializeVessels() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int vesselId = 0;
        
        // Initialize Pacific vessels
        LOG.info("Initializing {} Pacific vessels", config.getPacificVesselCount());
        for (int i = 0; i < config.getPacificVesselCount(); i++) {
            VesselState state = createVesselState(vesselId++, "PACIFIC");
            
            // Generate Pacific route
            PacificRouteGenerator routeGen = new PacificRouteGenerator(config.getPathVarianceDegreesLarge());
            state.setRoute(routeGen.generateRoute());
            
            // Set initial position at first waypoint
            if (!state.getRoute().isEmpty()) {
                state.setCurrentPosition(state.getRoute().get(0).toCoordinate());
            }
            
            // Random initial speed with ±10% variation
            double baseSpeed = config.getSpeedRangeMin() + 
                              random.nextDouble() * (config.getSpeedRangeMax() - config.getSpeedRangeMin());
            double speedVariation = 0.9 + random.nextDouble() * 0.2; // 0.9 to 1.1 (±10%)
            state.setCurrentSpeed(baseSpeed * speedVariation);
            
            VesselSimulator simulator = new VesselSimulator(state, darkPeriodManager,
                                                           config.getSpeedRangeMin(),
                                                           config.getSpeedRangeMax());
            simulators.add(simulator);
        }
        
        // Initialize Africa vessels
        LOG.info("Initializing {} Africa vessels", config.getAfricaVesselCount());
        for (int i = 0; i < config.getAfricaVesselCount(); i++) {
            VesselState state = createVesselState(vesselId++, "AFRICA");
            
            // Generate Africa route
            AfricaRouteGenerator routeGen = new AfricaRouteGenerator(config.getPathVarianceDegreesSmall());
            state.setRoute(routeGen.generateRoute());
            
            // Set initial position at first waypoint
            if (!state.getRoute().isEmpty()) {
                state.setCurrentPosition(state.getRoute().get(0).toCoordinate());
            }
            
            // Random initial speed with ±10% variation
            double baseSpeed = config.getSpeedRangeMin() + 
                              random.nextDouble() * (config.getSpeedRangeMax() - config.getSpeedRangeMin());
            double speedVariation = 0.9 + random.nextDouble() * 0.2; // 0.9 to 1.1 (±10%)
            state.setCurrentSpeed(baseSpeed * speedVariation);
            
            VesselSimulator simulator = new VesselSimulator(state, darkPeriodManager,
                                                           config.getSpeedRangeMin(),
                                                           config.getSpeedRangeMax());
            simulators.add(simulator);
        }
        
        LOG.info("Initialized {} total vessel simulators", simulators.size());
    }
    
    /**
     * Create a vessel state with unique MMSI and metadata.
     */
    private VesselState createVesselState(int vesselId, String route) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        
        VesselState state = new VesselState();
        state.setMmsi(String.format("%09d", 200000000 + vesselId));
        state.setVesselName("VESSEL_" + route + "_" + vesselId);
        
        // Assign ship type
        int typeIndex = vesselId % SHIP_TYPES.length;
        state.setShipType(SHIP_TYPES[typeIndex]);
        
        // Random initial course
        state.setCurrentCourse(random.nextDouble() * 360.0);
        
        return state;
    }
    
    /**
     * Get the number of active vessel simulators.
     */
    public int getVesselCount() {
        return simulators.size();
    }
    
    /**
     * Get the configuration.
     */
    public EnhancedMockAISSourceConfig getConfig() {
        return config;
    }
}
