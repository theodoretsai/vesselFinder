package com.ais.tracker.dto;

import com.ais.tracker.entity.Alert;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertResponse {
    private Long id;
    private String mmsi;
    private Double riskScore;
    private String description;
    private Double latitude;
    private Double longitude;
    private String status;
    private LocalDateTime createdAt;
    private Long acknowledgedBy;
    private LocalDateTime acknowledgedAt;
    
    public static AlertResponse fromEntity(Alert alert) {
        return new AlertResponse(
            alert.getId(),
            alert.getMmsi(),
            alert.getRiskScore(),
            alert.getDescription(),
            alert.getLatitude(),
            alert.getLongitude(),
            alert.getStatus(),
            alert.getCreatedAt(),
            alert.getAcknowledgedBy(),
            alert.getAcknowledgedAt()
        );
    }
}
