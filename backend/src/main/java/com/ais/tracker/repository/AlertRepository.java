package com.ais.tracker.repository;

import com.ais.tracker.entity.Alert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    
    Page<Alert> findByStatus(String status, Pageable pageable);
    
    Page<Alert> findByMmsi(String mmsi, Pageable pageable);
    
    @Query("SELECT a FROM Alert a WHERE a.status = :status ORDER BY a.riskScore DESC, a.createdAt DESC")
    Page<Alert> findActiveAlertsSortedByRisk(@Param("status") String status, Pageable pageable);
    
    @Query("SELECT a FROM Alert a WHERE a.riskScore >= :minScore")
    List<Alert> findByRiskScoreGreaterThanEqual(@Param("minScore") Integer minScore);
    
    @Query("SELECT a FROM Alert a WHERE a.createdAt BETWEEN :startDate AND :endDate")
    List<Alert> findByCreatedAtBetween(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT COUNT(a) FROM Alert a WHERE a.status = 'active'")
    Long countActiveAlerts();
    
    long countByStatus(String status);
}
