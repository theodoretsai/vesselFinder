package com.ais.tracker.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;

@Entity
@Table(name = "alerts", indexes = {
    @Index(name = "idx_status_score", columnList = "status, risk_score")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Alert {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "mmsi", length = 9)
    private String mmsi;
    
    @Column(name = "risk_score")
    private Double riskScore;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "latitude")
    private Double latitude;
    
    @Column(name = "longitude")
    private Double longitude;
    
    @Column(name = "status", length = 20)
    private String status; // 'active', 'acknowledged', 'resolved'
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;
    
    @Column(name = "acknowledged_by")
    private Long acknowledgedBy;
}
