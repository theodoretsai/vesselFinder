package com.ais.tracker.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.locationtech.jts.geom.Polygon;

@Entity
@Table(name = "protected_zones")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProtectedZone {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "zone_name")
    private String zoneName;
    
    @Column(name = "zone_type", length = 50)
    private String zoneType; // 'marine_reserve', 'eez', 'restricted'
    
    @Column(name = "geometry", columnDefinition = "geometry(Polygon,4326)")
    private Polygon geometry;
}
