package com.ais.tracker.controller;

import com.ais.tracker.service.DarkPeriodService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dark-periods")
public class DarkPeriodController {
    
    private final DarkPeriodService darkPeriodService;
    
    public DarkPeriodController(DarkPeriodService darkPeriodService) {
        this.darkPeriodService = darkPeriodService;
    }
    
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> queryDarkPeriods(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(required = false) Double minLat,
            @RequestParam(required = false) Double maxLat,
            @RequestParam(required = false) Double minLon,
            @RequestParam(required = false) Double maxLon,
            @RequestParam(required = false) String vesselType,
            @RequestParam(required = false) Integer minDuration) {
        
        List<Map<String, Object>> results = darkPeriodService.queryDarkPeriods(
            startTime,
            endTime,
            minLat,
            maxLat,
            minLon,
            maxLon,
            vesselType,
            minDuration
        );
        
        return ResponseEntity.ok(results);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getDarkPeriodById(@PathVariable String id) {
        try {
            Map<String, Object> result = darkPeriodService.getDarkPeriodById(id);
            return ResponseEntity.ok(result);
        } catch (UnsupportedOperationException e) {
            return ResponseEntity.status(501)
                .body(Map.of("error", "Dark period lookup by ID not yet implemented"));
        }
    }
    
    @GetMapping("/heatmap")
    public ResponseEntity<List<Map<String, Object>>> getHeatmap(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(required = false) String vesselType,
            @RequestParam(required = false) Integer minDuration) {
        
        List<Map<String, Object>> heatmap = darkPeriodService.generateHeatmap(
            startTime,
            endTime,
            vesselType,
            minDuration
        );
        
        return ResponseEntity.ok(heatmap);
    }
}
