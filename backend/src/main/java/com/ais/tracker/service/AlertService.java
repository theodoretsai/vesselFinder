package com.ais.tracker.service;

import com.ais.tracker.entity.Alert;
import com.ais.tracker.repository.AlertRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AlertService {
    
    private final AlertRepository alertRepository;
    private final AuditLogService auditLogService;
    
    public AlertService(AlertRepository alertRepository, AuditLogService auditLogService) {
        this.alertRepository = alertRepository;
        this.auditLogService = auditLogService;
    }
    
    /**
     * Create alert from high-risk dark period.
     */
    @Transactional
    public Alert createAlert(String mmsi, double riskScore, String description, 
                            double latitude, double longitude) {
        Alert alert = new Alert();
        alert.setMmsi(mmsi);
        alert.setRiskScore(riskScore);
        alert.setDescription(description);
        alert.setLatitude(latitude);
        alert.setLongitude(longitude);
        alert.setStatus("active");
        alert.setCreatedAt(LocalDateTime.now());
        
        return alertRepository.save(alert);
    }

    /**
     * Acknowledge an alert.
     */
    @Transactional
    public Alert acknowledgeAlert(Long alertId, Long userId) {
        Alert alert = alertRepository.findById(alertId)
            .orElseThrow(() -> new AlertNotFoundException("Alert not found"));
        
        alert.setStatus("acknowledged");
        alert.setAcknowledgedBy(userId);
        alert.setAcknowledgedAt(LocalDateTime.now());
        
        Alert savedAlert = alertRepository.save(alert);
        
        // Log the action
        auditLogService.logAlertAcknowledgment(userId, alertId);
        
        return savedAlert;
    }
    
    /**
     * Get all alerts with filtering and sorting.
     */
    public Page<Alert> getAlerts(String status, String vesselType, Pageable pageable) {
        if (status != null && !status.isEmpty()) {
            return alertRepository.findByStatus(status, pageable);
        }
        
        return alertRepository.findAll(pageable);
    }
    
    /**
     * Get alert by ID.
     */
    public Optional<Alert> getAlertById(Long alertId) {
        return alertRepository.findById(alertId);
    }
    
    /**
     * Get active alerts count.
     */
    public long getActiveAlertsCount() {
        return alertRepository.countByStatus("active");
    }
    
    public static class AlertNotFoundException extends RuntimeException {
        public AlertNotFoundException(String message) {
            super(message);
        }
    }
}
