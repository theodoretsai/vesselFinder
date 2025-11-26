package com.ais.tracker.repository;

import com.ais.tracker.entity.Vessel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface VesselRepository extends JpaRepository<Vessel, Long> {
    
    Optional<Vessel> findByMmsi(String mmsi);
    
    Page<Vessel> findByHighPriority(boolean highPriority, Pageable pageable);
    
    Page<Vessel> findByNameContainingIgnoreCase(String name, Pageable pageable);
    
    Page<Vessel> findByType(String type, Pageable pageable);
    
    long countByLastSeenAfter(LocalDateTime dateTime);
}
