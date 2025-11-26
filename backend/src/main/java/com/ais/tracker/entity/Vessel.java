package com.ais.tracker.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "vessels")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Vessel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "mmsi", length = 9, unique = true, nullable = false)
    private String mmsi;
    
    @Column(name = "name")
    private String name;
    
    @Column(name = "type", length = 50)
    private String type;
    
    @Column(name = "first_seen")
    private LocalDateTime firstSeen;
    
    @Column(name = "last_seen")
    private LocalDateTime lastSeen;
    
    @Column(name = "last_latitude")
    private Double lastLatitude;
    
    @Column(name = "last_longitude")
    private Double lastLongitude;
    
    @Column(name = "high_priority")
    private boolean highPriority = false;
}
