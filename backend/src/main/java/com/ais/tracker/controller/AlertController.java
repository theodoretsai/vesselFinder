package com.ais.tracker.controller;

import com.ais.tracker.entity.Alert;
import com.ais.tracker.repository.AlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {
    
    private static final Logger LOG = LoggerFactory.getLogger(AlertController.class);
    
    private final AlertRepository alertRepository;
    
    public AlertController(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }
    
    @GetMapping
    public ResponseEntity<Page<Alert>> getAlerts(
            @RequestParam(defaultValue = "active") String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        
        LOG.info("Fetching alerts with status: {}, page: {}, size: {}", status, page, size);
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Alert> alerts = alertRepository.findByStatus(status, pageRequest);
        
        LOG.info("Found {} alerts", alerts.getTotalElements());
        return ResponseEntity.ok(alerts);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Alert> getAlert(@PathVariable Long id) {
        return alertRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}/acknowledge")
    public ResponseEntity<Alert> acknowledgeAlert(@PathVariable Long id) {
        return alertRepository.findById(id)
                .map(alert -> {
                    alert.setStatus("acknowledged");
                    alert.setAcknowledgedAt(LocalDateTime.now());
                    // TODO: Set acknowledgedBy to current user ID
                    Alert updated = alertRepository.save(alert);
                    LOG.info("Alert {} acknowledged", id);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}/resolve")
    public ResponseEntity<Alert> resolveAlert(@PathVariable Long id) {
        return alertRepository.findById(id)
                .map(alert -> {
                    alert.setStatus("resolved");
                    Alert updated = alertRepository.save(alert);
                    LOG.info("Alert {} resolved", id);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
