package com.ais.tracker.repository;

import com.ais.tracker.entity.VesselPosition;
import com.ais.tracker.entity.VesselPositionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Repository for querying vessel position data from TimescaleDB.
 * Provides optimized queries for latest positions and historical data.
 */
@Repository
public interface VesselPositionRepository extends JpaRepository<VesselPosition, VesselPositionId> {
    
    /**
     * Find the latest position for each vessel.
     * Uses a subquery to get the most recent timestamp per MMSI.
     * 
     * @return List of latest positions for all vessels
     */
    @Query("SELECT vp FROM VesselPosition vp WHERE vp.time = " +
           "(SELECT MAX(vp2.time) FROM VesselPosition vp2 WHERE vp2.mmsi = vp.mmsi) " +
           "ORDER BY vp.mmsi")
    List<VesselPosition> findLatestPositions();
    
    /**
     * Find the most recent position for a specific vessel by MMSI.
     * 
     * @param mmsi The vessel's MMSI identifier
     * @return Optional containing the latest position, or empty if not found
     */
    @Query("SELECT vp FROM VesselPosition vp WHERE vp.mmsi = :mmsi " +
           "ORDER BY vp.time DESC LIMIT 1")
    Optional<VesselPosition> findLatestByMmsi(@Param("mmsi") String mmsi);
    
    /**
     * Find historical positions for a vessel within a time range.
     * Results are ordered chronologically.
     * 
     * @param mmsi The vessel's MMSI identifier
     * @param startTime Start of the time range (inclusive)
     * @param endTime End of the time range (inclusive)
     * @return List of positions within the time range
     */
    @Query("SELECT vp FROM VesselPosition vp WHERE vp.mmsi = :mmsi " +
           "AND vp.time BETWEEN :startTime AND :endTime ORDER BY vp.time")
    List<VesselPosition> findHistoryByMmsi(@Param("mmsi") String mmsi,
                                           @Param("startTime") Instant startTime,
                                           @Param("endTime") Instant endTime);
    
    /**
     * Find all positions within a time range across all vessels.
     * Useful for analytics and bulk queries.
     * 
     * @param startTime Start of the time range (inclusive)
     * @param endTime End of the time range (inclusive)
     * @return List of all positions within the time range
     */
    @Query("SELECT vp FROM VesselPosition vp WHERE vp.time BETWEEN :startTime AND :endTime " +
           "ORDER BY vp.time DESC")
    List<VesselPosition> findAllByTimeRange(@Param("startTime") Instant startTime,
                                            @Param("endTime") Instant endTime);
    
    /**
     * Count total positions for a specific vessel.
     * 
     * @param mmsi The vessel's MMSI identifier
     * @return Total number of position reports
     */
    @Query("SELECT COUNT(vp) FROM VesselPosition vp WHERE vp.mmsi = :mmsi")
    long countByMmsi(@Param("mmsi") String mmsi);
    
    /**
     * Find distinct MMSIs of vessels that have reported positions since the given time.
     * Used for calculating active vessel counts.
     * 
     * @param since Only include vessels with positions after this time
     * @return List of distinct MMSI identifiers
     */
    @Query("SELECT DISTINCT vp.mmsi FROM VesselPosition vp WHERE vp.time >= :since")
    List<String> findActiveVessels(@Param("since") Instant since);
    
    /**
     * Find the last two positions for a specific vessel.
     * Used for calculating speed and course from position changes.
     * 
     * @param mmsi The vessel's MMSI identifier
     * @return List of the two most recent positions (newest first)
     */
    @Query("SELECT vp FROM VesselPosition vp WHERE vp.mmsi = :mmsi " +
           "ORDER BY vp.time DESC LIMIT 2")
    List<VesselPosition> findLastTwoPositions(@Param("mmsi") String mmsi);
}
