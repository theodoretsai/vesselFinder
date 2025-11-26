package com.ais.tracker.operator;

import com.ais.tracker.model.DarkPeriodEvent;
import com.ais.tracker.model.PositionReport;
import org.apache.flink.api.common.state.ValueState;
import org.apache.flink.api.common.state.ValueStateDescriptor;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.streaming.api.functions.KeyedProcessFunction;
import org.apache.flink.util.Collector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gap Detector Operator that detects when vessels stop transmitting AIS signals.
 * 
 * Keyed by MMSI to track each vessel independently.
 * Maintains state for last position and expected next report time.
 * Emits DarkPeriodStart when timer fires without new report (3x expected interval).
 * Emits DarkPeriodEnd when vessel reappears.
 */
public class GapDetectorOperator extends KeyedProcessFunction<String, PositionReport, DarkPeriodEvent> {
    
    private static final Logger LOG = LoggerFactory.getLogger(GapDetectorOperator.class);
    
    // State
    private transient ValueState<PositionReport> lastPositionState;
    private transient ValueState<Long> expectedNextReportState;
    private transient ValueState<String> darkPeriodIdState;
    
    // AIS reporting intervals based on vessel speed (in milliseconds)
    private static final long HIGH_SPEED_INTERVAL = 10000; // 10 seconds for speed > 23 knots
    private static final long NORMAL_SPEED_INTERVAL = 10000; // 10 seconds for 3-23 knots
    private static final long LOW_SPEED_INTERVAL = 180000; // 3 minutes for speed < 3 knots
    private static final long ANCHORED_INTERVAL = 180000; // 3 minutes for anchored
    
    // Multiplier for dark period detection (3x expected interval)
    private static final int DARK_PERIOD_MULTIPLIER = 3;
    
    @Override
    public void open(Configuration parameters) throws Exception {
        super.open(parameters);
        
        // Initialize state
        lastPositionState = getRuntimeContext().getState(
            new ValueStateDescriptor<>("lastPosition", PositionReport.class)
        );
        
        expectedNextReportState = getRuntimeContext().getState(
            new ValueStateDescriptor<>("expectedNextReport", Long.class)
        );
        
        darkPeriodIdState = getRuntimeContext().getState(
            new ValueStateDescriptor<>("darkPeriodId", String.class)
        );
    }
    
    @Override
    public void processElement(PositionReport report, Context ctx, Collector<DarkPeriodEvent> out) throws Exception {
        String mmsi = report.getMmsi();
        long currentTime = report.getTimestamp();
        
        // Get last position
        PositionReport lastPosition = lastPositionState.value();
        String currentDarkPeriodId = darkPeriodIdState.value();
        
        if (lastPosition != null && currentDarkPeriodId != null) {
            // Vessel was dark and has now reappeared
            DarkPeriodEvent endEvent = DarkPeriodEvent.createEnd(
                currentDarkPeriodId,
                mmsi,
                report
            );
            
            out.collect(endEvent);
            LOG.debug("Vessel {} reappeared after dark period {}", mmsi, currentDarkPeriodId);
            
            // Clear dark period state
            darkPeriodIdState.clear();
        }
        
        // Update last position
        lastPositionState.update(report);
        
        // Calculate expected next report time based on speed
        long expectedInterval = calculateExpectedInterval(report.getSpeedOverGround());
        long darkThreshold = expectedInterval * DARK_PERIOD_MULTIPLIER;
        long expectedNextReport = currentTime + darkThreshold;
        
        // Update expected next report state
        expectedNextReportState.update(expectedNextReport);
        
        // Register timer for dark period detection
        ctx.timerService().registerEventTimeTimer(expectedNextReport);
        
        LOG.trace("Vessel {} position updated, next report expected at {}", 
                 mmsi, expectedNextReport);
    }
    
    @Override
    public void onTimer(long timestamp, OnTimerContext ctx, Collector<DarkPeriodEvent> out) throws Exception {
        // Timer fired - vessel may have gone dark
        String mmsi = ctx.getCurrentKey();
        
        Long expectedNextReport = expectedNextReportState.value();
        PositionReport lastPosition = lastPositionState.value();
        String currentDarkPeriodId = darkPeriodIdState.value();
        
        // Check if this timer is still valid (not superseded by a new position report)
        if (expectedNextReport != null && timestamp >= expectedNextReport && currentDarkPeriodId == null) {
            // Vessel has gone dark
            if (lastPosition != null) {
                DarkPeriodEvent startEvent = DarkPeriodEvent.createStart(mmsi, lastPosition);
                out.collect(startEvent);
                
                // Store dark period ID
                darkPeriodIdState.update(startEvent.getDarkPeriodId());
                
                LOG.info("Vessel {} went dark at position ({}, {}), dark period ID: {}", 
                        mmsi, lastPosition.getLatitude(), lastPosition.getLongitude(), 
                        startEvent.getDarkPeriodId());
            }
        }
    }
    
    /**
     * Calculate expected reporting interval based on vessel speed.
     * 
     * AIS reporting intervals (IMO standard):
     * - Speed > 23 knots: 2 seconds
     * - Speed 14-23 knots: 6 seconds  
     * - Speed 3-14 knots: 10 seconds
     * - Speed 0-3 knots: 3 minutes
     * - Anchored: 3 minutes
     * 
     * For simplicity, we use:
     * - High speed (>23 knots): 10 seconds
     * - Normal speed (3-23 knots): 10 seconds
     * - Low speed (<3 knots): 3 minutes
     */
    private long calculateExpectedInterval(double speedKnots) {
        if (speedKnots > 23.0) {
            return HIGH_SPEED_INTERVAL;
        } else if (speedKnots >= 3.0) {
            return NORMAL_SPEED_INTERVAL;
        } else {
            return LOW_SPEED_INTERVAL;
        }
    }
}
