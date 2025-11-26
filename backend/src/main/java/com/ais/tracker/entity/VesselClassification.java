package com.ais.tracker.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "vessel_classifications", indexes = {
    @Index(name = "idx_mmsi_time", columnList = "mmsi, classified_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VesselClassification {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "mmsi", length = 9, nullable = false)
    private String mmsi;
    
    @Column(name = "ship_type")
    private Integer shipType;
    
    @Column(name = "ship_type_name", length = 50)
    private String shipTypeName;
    
    @Column(name = "classified_at")
    private LocalDateTime classifiedAt;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mmsi", referencedColumnName = "mmsi", insertable = false, updatable = false)
    private Vessel vessel;
}
