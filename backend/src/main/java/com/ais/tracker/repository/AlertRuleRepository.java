package com.ais.tracker.repository;

import com.ais.tracker.entity.AlertRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, Long> {
    
    List<AlertRule> findByActiveTrue();
    
    @Query("SELECT ar FROM AlertRule ar WHERE ar.active = true AND ar.minRiskScore <= :riskScore")
    List<AlertRule> findApplicableRules(Integer riskScore);
}
