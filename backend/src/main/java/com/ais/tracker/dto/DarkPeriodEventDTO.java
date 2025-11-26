package com.ais.tracker.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DarkPeriodEventDTO {

    private String darkPeriodId;
    
    private String mmsi;

    private String type; // "START" or "END"
    
    private Long timestamp;

    private Double latitude;

    private Double longitude;

    private Double reappearLatitude;

    private Double reappearLongitude;
}
