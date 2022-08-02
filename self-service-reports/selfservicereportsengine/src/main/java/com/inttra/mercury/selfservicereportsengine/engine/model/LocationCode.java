package com.inttra.mercury.selfservicereportsengine.engine.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class LocationCode {

    private Long geographyAreaId;
    private String unlocCode;
    private String countryName;
}
