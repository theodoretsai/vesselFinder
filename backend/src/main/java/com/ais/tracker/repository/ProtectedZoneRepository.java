package com.ais.tracker.repository;

import com.ais.tracker.entity.ProtectedZone;
import org.locationtech.jts.geom.Point;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProtectedZoneRepository extends JpaRepository<ProtectedZone, Long> {
    
    List<ProtectedZone> findByZoneType(String zoneType);
    
    @Query(value = "SELECT * FROM protected_zones WHERE ST_DWithin(geometry, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography, :distanceMeters)", 
           nativeQuery = true)
    List<ProtectedZone> findZonesWithinDistance(
        @Param("latitude") double latitude, 
        @Param("longitude") double longitude, 
        @Param("distanceMeters") double distanceMeters
    );
    
    @Query(value = "SELECT * FROM protected_zones WHERE ST_Contains(geometry, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326))", 
           nativeQuery = true)
    List<ProtectedZone> findZonesContainingPoint(
        @Param("latitude") double latitude, 
        @Param("longitude") double longitude
    );
}
