package com.inttra.mercury.booking.networkservices.geography.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Geography {

    private Integer locationId;

    private String locationName;

    private String subdivisionName;

    private Integer countryId;

    private String countryName;

    private String unLocode;
    
}