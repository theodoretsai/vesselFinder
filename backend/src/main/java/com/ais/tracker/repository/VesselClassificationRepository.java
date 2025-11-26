package com.ais.tracker.repository;

import com.ais.tracker.entity.VesselClassification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VesselClassificationRepository extends JpaRepository<VesselClassification, Long> {
    
    List<VesselClassification> findByMmsiOrderByClassifiedAtDesc(String mmsi);
    
    @Query("SELECT vc FROM VesselClassification vc WHERE vc.mmsi = :mmsi ORDER BY vc.classifiedAt DESC")
    List<VesselClassification> findClassificationHistoryByMmsi(@Param("mmsi") String mmsi);
}
