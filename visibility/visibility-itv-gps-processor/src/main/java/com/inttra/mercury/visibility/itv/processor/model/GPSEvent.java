package com.inttra.mercury.visibility.itv.processor.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GPSEvent {
    private String code;
    private LocalDateTime eventDateTime;
    private String description;
    private GeoCoordinates geoCoordinates;
    private LocalDateTime gpsUpdateDate;
}
