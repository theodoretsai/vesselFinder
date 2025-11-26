package com.ais.tracker.dto;

import com.ais.tracker.entity.Vessel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VesselResponse {
    private Long id;
    private String mmsi;
    private String name;
    private String type;
    private LocalDateTime firstSeen;
    private LocalDateTime lastSeen;
    private Double lastLatitude;
    private Double lastLongitude;
    private boolean highPriority;
    
    public static VesselResponse fromEntity(Vessel vessel) {
        return new VesselResponse(
            vessel.getId(),
            vessel.getMmsi(),
            vessel.getName(),
            vessel.getType(),
            vessel.getFirstSeen(),
            vessel.getLastSeen(),
            vessel.getLastLatitude(),
            vessel.getLastLongitude(),
            vessel.isHighPriority()
        );
    }
}
