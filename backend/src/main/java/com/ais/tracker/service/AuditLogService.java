package com.ais.tracker.service;

import com.ais.tracker.entity.AuditLog;
import com.ais.tracker.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuditLogService {
    
    private final AuditLogRepository auditLogRepository;
    
    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }
    
    /**
     * Log a user action.
     */
    @Transactional
    public void logAction(Long userId, String action, String entityType, Long entityId, String details) {
        AuditLog log = new AuditLog();
        log.setUserId(userId);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDetails(details);
        log.setTimestamp(LocalDateTime.now());
        
        auditLogRepository.save(log);
    }
    
    /**
     * Log user creation.
     */
    public void logUserCreation(Long adminUserId, Long newUserId, String username) {
        logAction(
            adminUserId,
            "CREATE_USER",
            "User",
            newUserId,
            String.format("Created user: %s", username)
        );
    }
    
    /**
     * Log user update.
     */
    public void logUserUpdate(Long adminUserId, Long targetUserId, String username, String changes) {
        logAction(
            adminUserId,
            "UPDATE_USER",
            "User",
            targetUserId,
            String.format("Updated user %s: %s", username, changes)
        );
    }
    
    /**
     * Log user deactivation.
     */
    public void logUserDeactivation(Long adminUserId, Long targetUserId, String username) {
        logAction(
            adminUserId,
            "DEACTIVATE_USER",
            "User",
            targetUserId,
            String.format("Deactivated user: %s", username)
        );
    }
    
    /**
     * Log alert acknowledgment.
     */
    public void logAlertAcknowledgment(Long userId, Long alertId) {
        logAction(
            userId,
            "ACKNOWLEDGE_ALERT",
            "Alert",
            alertId,
            "Alert acknowledged"
        );
    }
    
    /**
     * Log alert rule creation.
     */
    public void logAlertRuleCreation(Long userId, Long ruleId, String ruleName) {
        logAction(
            userId,
            "CREATE_ALERT_RULE",
            "AlertRule",
            ruleId,
            String.format("Created alert rule: %s", ruleName)
        );
    }
}
