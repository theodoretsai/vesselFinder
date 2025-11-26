package com.ais.tracker.controller;

import com.ais.tracker.dto.VesselResponse;
import com.ais.tracker.entity.Vessel;
import com.ais.tracker.repository.VesselPositionRepository;
import com.ais.tracker.service.VesselService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/vessels")
public class VesselController {
    
    private static final Logger LOG = LoggerFactory.getLogger(VesselController.class);
    
    private final VesselService vesselService;
    private final VesselPositionRepository positionRepository;
    
    public VesselController(VesselService vesselService, VesselPositionRepository positionRepository) {
        this.vesselService = vesselService;
        this.positionRepository = positionRepository;
    }
    
    @GetMapping
    public ResponseEntity<Page<VesselResponse>> getAllVessels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "lastSeen") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Boolean highPriority) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") 
            ? Sort.by(sortBy).ascending() 
            : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Vessel> vessels;
        
        if (highPriority != null && highPriority) {
            vessels = vesselService.getHighPriorityVessels(pageable);
        } else if (type != null && !type.isEmpty()) {
            vessels = vesselService.getVesselsByType(type, pageable);
        } else if (name != null && !name.isEmpty()) {
            vessels = vesselService.searchVesselsByName(name, pageable);
        } else {
            vessels = vesselService.getAllVessels(pageable);
        }
        
        Page<VesselResponse> response = vessels.map(VesselResponse::fromEntity);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{mmsi}")
    public ResponseEntity<?> getVesselByMmsi(@PathVariable String mmsi) {
        return vesselService.getVesselByMmsi(mmsi)
            .map(vessel -> ResponseEntity.ok(VesselResponse.fromEntity(vessel)))
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(null));
    }
    
    @PutMapping("/{mmsi}/priority")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public ResponseEntity<?> setVesselPriority(
            @PathVariable String mmsi,
            @RequestBody Map<String, Boolean> request) {
        try {
            Boolean highPriority = request.get("highPriority");
            if (highPriority == null) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "highPriority field is required"));
            }
            
            vesselService.setHighPriority(mmsi, highPriority);
            return ResponseEntity.ok(Map.of("message", "Vessel priority updated"));
        } catch (VesselService.VesselNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Get active vessel positions from TimescaleDB.
     * Returns the latest position for each vessel.
     * 
     * @return List of vessel positions
     */
    @GetMapping("/positions")
    public ResponseEntity<?> getActiveVesselPositions() {
        try {
            LOG.info("Querying active vessel positions from TimescaleDB");
            
            List<com.ais.tracker.entity.VesselPosition> positions = positionRepository.findLatestPositions();
            
            // Convert entity to DTO
            List<com.ais.tracker.dto.VesselPosition> dtoPositions = positions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            
            LOG.info("Found {} active vessel positions", dtoPositions.size());
            return ResponseEntity.ok(dtoPositions);
            
        } catch (Exception e) {
            LOG.error("Unexpected error querying vessel positions", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Get vessel summaries with calculated speed and course.
     * Speed and course are calculated from the last two position reports.
     * 
     * @return List of vessel summaries
     */
    @GetMapping("/summaries")
    public ResponseEntity<?> getVesselSummaries() {
        try {
            LOG.info("Querying vessel summaries with calculated speed/course");
            
            List<com.ais.tracker.entity.VesselPosition> latestPositions = positionRepository.findLatestPositions();
            
            List<com.ais.tracker.dto.VesselSummary> summaries = latestPositions.stream()
                .map(this::calculateVesselSummary)
                .collect(Collectors.toList());
            
            LOG.info("Generated {} vessel summaries", summaries.size());
            return ResponseEntity.ok(summaries);
            
        } catch (Exception e) {
            LOG.error("Unexpected error generating vessel summaries", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Get position history for a specific vessel.
     * 
     * @param mmsi Vessel MMSI
     * @param startTime Start time in milliseconds
     * @param endTime End time in milliseconds
     * @return List of position reports
     */
    @GetMapping("/{mmsi}/history")
    public ResponseEntity<?> getVesselHistory(
            @PathVariable String mmsi,
            @RequestParam long startTime,
            @RequestParam long endTime) {
        try {
            LOG.info("Querying position history for vessel {} ({}ms to {}ms)", 
                    mmsi, startTime, endTime);
            
            Instant start = Instant.ofEpochMilli(startTime);
            Instant end = Instant.ofEpochMilli(endTime);
            
            List<com.ais.tracker.entity.VesselPosition> positions = 
                positionRepository.findHistoryByMmsi(mmsi, start, end);
            
            // Convert entity to DTO
            List<com.ais.tracker.dto.VesselPosition> dtoPositions = positions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            
            LOG.info("Found {} position reports for vessel {}", dtoPositions.size(), mmsi);
            return ResponseEntity.ok(dtoPositions);
            
        } catch (Exception e) {
            LOG.error("Unexpected error querying vessel history for MMSI: {}", mmsi, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Get the latest position for a specific vessel.
     * 
     * @param mmsi Vessel MMSI
     * @return Latest position or 404 if not found
     */
    @GetMapping("/{mmsi}/position")
    public ResponseEntity<?> getLatestPosition(@PathVariable String mmsi) {
        try {
            LOG.info("Querying latest position for vessel {}", mmsi);
            
            return positionRepository.findLatestByMmsi(mmsi)
                .<ResponseEntity<?>>map(position -> {
                    com.ais.tracker.dto.VesselPosition dto = convertToDTO(position);
                    LOG.info("Found latest position for vessel {} at {}", mmsi, dto.getTimestamp());
                    return ResponseEntity.ok(dto);
                })
                .orElseGet(() -> {
                    LOG.info("No position found for vessel {}", mmsi);
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "No position data found for vessel " + mmsi));
                });
            
        } catch (Exception e) {
            LOG.error("Unexpected error querying latest position for MMSI: {}", mmsi, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Internal server error: " + e.getMessage()));
        }
    }
    
    /**
     * Convert VesselPosition entity to DTO.
     */
    private com.ais.tracker.dto.VesselPosition convertToDTO(com.ais.tracker.entity.VesselPosition entity) {
        LocalDateTime timestamp = LocalDateTime.ofInstant(entity.getTime(), ZoneId.systemDefault());
        
        return new com.ais.tracker.dto.VesselPosition(
            entity.getMmsi(),
            entity.getLatitude(),
            entity.getLongitude(),
            entity.getSpeedOverGround(),
            entity.getCourseOverGround(),
            timestamp,
            entity.getVesselName(),
            entity.getShipType()
        );
    }
    
    /**
     * Calculate vessel summary with speed and course from last two positions.
     */
    private com.ais.tracker.dto.VesselSummary calculateVesselSummary(com.ais.tracker.entity.VesselPosition latest) {
        String mmsi = latest.getMmsi();
        List<com.ais.tracker.entity.VesselPosition> lastTwo = positionRepository.findLastTwoPositions(mmsi);
        
        Double calculatedSpeed = null;
        Double calculatedCourse = null;
        
        // Calculate speed and course if we have two positions
        if (lastTwo.size() == 2) {
            com.ais.tracker.entity.VesselPosition pos1 = lastTwo.get(1); // older
            com.ais.tracker.entity.VesselPosition pos2 = lastTwo.get(0); // newer
            
            // Calculate distance in nautical miles using Haversine formula
            double distance = calculateDistance(
                pos1.getLatitude(), pos1.getLongitude(),
                pos2.getLatitude(), pos2.getLongitude()
            );
            
            // Calculate time difference in hours
            long timeDiffSeconds = pos2.getTime().getEpochSecond() - pos1.getTime().getEpochSecond();
            double timeDiffHours = timeDiffSeconds / 3600.0;
            
            // Calculate speed in knots (nautical miles per hour)
            if (timeDiffHours > 0) {
                calculatedSpeed = distance / timeDiffHours;
            }
            
            // Calculate course (bearing) in degrees
            calculatedCourse = calculateBearing(
                pos1.getLatitude(), pos1.getLongitude(),
                pos2.getLatitude(), pos2.getLongitude()
            );
        }
        
        String vesselType = vesselService.classifyShipType(latest.getShipType() != null ? latest.getShipType() : 0);
        LocalDateTime lastSeen = LocalDateTime.ofInstant(latest.getTime(), ZoneId.systemDefault());
        
        return new com.ais.tracker.dto.VesselSummary(
            mmsi,
            latest.getVesselName() != null ? latest.getVesselName() : "Vessel " + mmsi,
            vesselType,
            latest.getLatitude(),
            latest.getLongitude(),
            calculatedSpeed,
            calculatedCourse,
            lastSeen,
            latest.getShipType()
        );
    }
    
    /**
     * Calculate distance between two points using Haversine formula.
     * Returns distance in nautical miles.
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final double EARTH_RADIUS_NM = 3440.065; // Earth radius in nautical miles
        
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS_NM * c;
    }
    
    /**
     * Calculate bearing (course) between two points.
     * Returns bearing in degrees (0-360).
     */
    private double calculateBearing(double lat1, double lon1, double lat2, double lon2) {
        double dLon = Math.toRadians(lon2 - lon1);
        double lat1Rad = Math.toRadians(lat1);
        double lat2Rad = Math.toRadians(lat2);
        
        double y = Math.sin(dLon) * Math.cos(lat2Rad);
        double x = Math.cos(lat1Rad) * Math.sin(lat2Rad) -
                   Math.sin(lat1Rad) * Math.cos(lat2Rad) * Math.cos(dLon);
        
        double bearing = Math.toDegrees(Math.atan2(y, x));
        
        // Normalize to 0-360
        return (bearing + 360) % 360;
    }
}
