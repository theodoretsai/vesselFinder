package com.ais.tracker.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.Polygon;

@Entity
@Table(name = "alert_rules")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertRule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "rule_name")
    private String ruleName;
    
    @Column(name = "vessel_types", columnDefinition = "int[]")
    private Integer[] vesselTypes;
    
    @Column(name = "geographic_area", columnDefinition = "geometry(Polygon,4326)")
    private Polygon geographicArea;
    
    @Column(name = "pattern_types", columnDefinition = "text[]")
    private String[] patternTypes;
    
    @Column(name = "min_risk_score")
    private Integer minRiskScore;
    
    @Column(name = "active")
    private Boolean active = true;
}
