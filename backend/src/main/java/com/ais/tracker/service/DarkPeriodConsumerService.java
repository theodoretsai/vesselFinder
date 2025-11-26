package com.ais.tracker.service;

import com.ais.tracker.dto.DarkPeriodEventDTO;
import com.ais.tracker.entity.Alert;
import com.ais.tracker.repository.AlertRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class DarkPeriodConsumerService {
    
    private static final Logger LOG = LoggerFactory.getLogger(DarkPeriodConsumerService.class);
    
    private final AlertRepository alertRepository;
    private final ObjectMapper objectMapper;
    
    public DarkPeriodConsumerService(AlertRepository alertRepository, ObjectMapper objectMapper) {
        this.alertRepository = alertRepository;
        this.objectMapper = objectMapper;
    }
    
    @KafkaListener(topics = "dark-period-events", groupId = "ais-backend")
    @Transactional
    public void consumeDarkPeriodEvent(String message) {
        try {
            DarkPeriodEventDTO event = objectMapper.readValue(message, DarkPeriodEventDTO.class);
            
            if ("START".equals(event.getType())) {
                handleDarkPeriodStart(event);
            } else if ("END".equals(event.getType())) {
                handleDarkPeriodEnd(event);
            }
            
        } catch (Exception e) {
            LOG.error("Failed to process dark period event: {}", message, e);
        }
    }
    
    private void handleDarkPeriodStart(DarkPeriodEventDTO event) {
        LOG.info("Vessel {} went dark at ({}, {})", 
                event.getMmsi(), event.getLatitude(), event.getLongitude());
        
        // Create alert for dark period start
        Alert alert = Alert.builder()
                .mmsi(event.getMmsi())
                .riskScore(0.8) // High risk for going dark
                .description(String.format(
                    "Vessel %s stopped transmitting AIS signals at position (%.4f, %.4f). Dark Period ID: %s",
                    event.getMmsi(), event.getLatitude(), event.getLongitude(), event.getDarkPeriodId()
                ))
                .latitude(event.getLatitude())
                .longitude(event.getLongitude())
                .status("active")
                .createdAt(java.time.LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(event.getTimestamp()), 
                    java.time.ZoneId.systemDefault()
                ))
                .build();
        
        alertRepository.save(alert);
        LOG.info("Created alert for dark period start: {}", event.getDarkPeriodId());
    }
    
    private void handleDarkPeriodEnd(DarkPeriodEventDTO event) {
        // For END events, use reappearLatitude/Longitude if available, otherwise fall back to latitude/longitude
        Double lat = event.getReappearLatitude() != null ? event.getReappearLatitude() : event.getLatitude();
        Double lon = event.getReappearLongitude() != null ? event.getReappearLongitude() : event.getLongitude();
        
        LOG.info("Vessel {} reappeared at ({}, {})", event.getMmsi(), lat, lon);
        
        // Create alert for dark period end
        Alert alert = Alert.builder()
                .mmsi(event.getMmsi())
                .riskScore(0.5) // Medium risk for reappearing
                .description(String.format(
                    "Vessel %s resumed transmitting AIS signals at position (%.4f, %.4f). Dark Period ID: %s",
                    event.getMmsi(), lat, lon, event.getDarkPeriodId()
                ))
                .latitude(lat)
                .longitude(lon)
                .status("active")
                .createdAt(java.time.LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(event.getTimestamp()), 
                    java.time.ZoneId.systemDefault()
                ))
                .build();
        
        alertRepository.save(alert);
        LOG.info("Created alert for dark period end: {}", event.getDarkPeriodId());
    }
}
