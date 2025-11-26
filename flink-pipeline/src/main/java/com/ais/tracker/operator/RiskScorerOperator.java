package com.ais.tracker.operator;

import com.ais.tracker.model.DarkPeriodEvent;
import com.ais.tracker.model.ScoredDarkPeriod;
import com.ais.tracker.model.SuspiciousPattern;
import com.ais.tracker.util.DarkPeriodAnalyzer;
import org.apache.flink.api.common.state.ListState;
import org.apache.flink.api.common.state.ListStateDescriptor;
import org.apache.flink.api.common.state.ValueState;
import org.apache.flink.api.common.state.ValueStateDescriptor;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.streaming.api.functions.co.KeyedCoProcessFunction;
import org.apache.flink.util.Collector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Risk Scorer Operator that calculates risk scores for dark periods.
 * 
 * Aggregates suspicious patterns and applies weighted scoring.
 * Formula: risk_score = base_score (20) + Σ(pattern_weight × pattern_severity)
 * 
 * Pattern weights:
 * - PROTECTED_ZONE: 30
 * - RENDEZVOUS: 25
 * - HABITUAL: 15
 * - BORDER_EVASION: 20
 */
public class RiskScorerOperator extends KeyedCoProcessFunction<String, DarkPeriodEvent, SuspiciousPattern, ScoredDarkPeriod> {
    
    private static final Logger LOG = LoggerFactory.getLogger(RiskScorerOperator.class);
    
    private static final int BASE_SCORE = 20;
    
    private static final Map<SuspiciousPattern.PatternType, Integer> PATTERN_WEIGHTS = new HashMap<>();
    static {
        PATTERN_WEIGHTS.put(SuspiciousPattern.PatternType.PROTECTED_ZONE, 30);
        PATTERN_WEIGHTS.put(SuspiciousPattern.PatternType.RENDEZVOUS, 25);
        PATTERN_WEIGHTS.put(SuspiciousPattern.PatternType.HABITUAL, 15);
        PATTERN_WEIGHTS.put(SuspiciousPattern.PatternType.BORDER_EVASION, 20);
    }
    
    // State
    private transient ValueState<DarkPeriodEvent> darkPeriodStartState;
    private transient ValueState<DarkPeriodEvent> darkPeriodEndState;
    private transient ListState<SuspiciousPattern> patternsState;
    
    @Override
    public void open(Configuration parameters) throws Exception {
        super.open(parameters);
        
        darkPeriodStartState = getRuntimeContext().getState(
            new ValueStateDescriptor<>("darkPeriodStart", DarkPeriodEvent.class)
        );
        
        darkPeriodEndState = getRuntimeContext().getState(
            new ValueStateDescriptor<>("darkPeriodEnd", DarkPeriodEvent.class)
        );
        
        patternsState = getRuntimeContext().getListState(
            new ListStateDescriptor<>("patterns", SuspiciousPattern.class)
        );
    }
    
    @Override
    public void processElement1(DarkPeriodEvent event, Context ctx, Collector<ScoredDarkPeriod> out) throws Exception {
        // Process dark period events (stream 1)
        
        if (event.getType() == DarkPeriodEvent.Type.START) {
            // Store start event
            darkPeriodStartState.update(event);
            LOG.debug("Stored dark period start for {}", event.getDarkPeriodId());
            
        } else if (event.getType() == DarkPeriodEvent.Type.END) {
            // Store end event
            darkPeriodEndState.update(event);
            LOG.debug("Stored dark period end for {}", event.getDarkPeriodId());
            
            // Try to emit scored dark period
            tryEmitScoredDarkPeriod(out);
        }
    }
    
    @Override
    public void processElement2(SuspiciousPattern pattern, Context ctx, Collector<ScoredDarkPeriod> out) throws Exception {
        // Process suspicious patterns (stream 2)
        patternsState.add(pattern);
        LOG.debug("Added pattern {} for dark period {}", pattern.getPatternType(), pattern.getDarkPeriodId());
        
        // Try to emit scored dark period
        tryEmitScoredDarkPeriod(out);
    }
    
    /**
     * Try to emit a scored dark period if we have both start and end events.
     */
    private void tryEmitScoredDarkPeriod(Collector<ScoredDarkPeriod> out) throws Exception {
        DarkPeriodEvent start = darkPeriodStartState.value();
        DarkPeriodEvent end = darkPeriodEndState.value();
        
        if (start != null && end != null) {
            // We have a complete dark period, calculate score
            List<SuspiciousPattern> patterns = new ArrayList<>();
            for (SuspiciousPattern pattern : patternsState.get()) {
                patterns.add(pattern);
            }
            
            // Calculate risk score
            int riskScore = calculateRiskScore(patterns);
            
            // Calculate duration and distance
            long durationMinutes = DarkPeriodAnalyzer.calculateDurationMinutes(
                start.getTimestamp(), end.getTimestamp()
            );
            
            double distance = DarkPeriodAnalyzer.calculateDistance(
                start.getLatitude(), start.getLongitude(),
                end.getLatitude(), end.getLongitude()
            );
            
            // Create scored dark period
            ScoredDarkPeriod scored = new ScoredDarkPeriod(
                start.getDarkPeriodId(),
                start.getMmsi(),
                start.getTimestamp(),
                end.getTimestamp(),
                start.getLatitude(),
                start.getLongitude(),
                end.getLatitude(),
                end.getLongitude(),
                durationMinutes,
                distance,
                riskScore
            );
            
            // Add pattern types
            for (SuspiciousPattern pattern : patterns) {
                scored.addPatternType(pattern.getPatternType().name());
            }
            
            // Add metadata
            scored.getMetadata().put("patternCount", patterns.size());
            scored.getMetadata().put("longDuration", 
                DarkPeriodAnalyzer.isLongDuration(start.getTimestamp(), end.getTimestamp()));
            
            out.collect(scored);
            
            LOG.info("Emitted scored dark period {} with risk score {} and {} patterns",
                    scored.getDarkPeriodId(), riskScore, patterns.size());
            
            // Clear state
            darkPeriodStartState.clear();
            darkPeriodEndState.clear();
            patternsState.clear();
        }
    }
    
    /**
     * Calculate risk score based on patterns.
     * Formula: base_score + Σ(pattern_weight × pattern_severity)
     */
    private int calculateRiskScore(List<SuspiciousPattern> patterns) {
        int score = BASE_SCORE;
        
        for (SuspiciousPattern pattern : patterns) {
            Integer weight = PATTERN_WEIGHTS.get(pattern.getPatternType());
            if (weight != null) {
                score += (int) (weight * pattern.getSeverity());
            }
        }
        
        return score;
    }
}
