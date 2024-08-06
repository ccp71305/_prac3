package com.inttra.mercury.oceanschedules.client.timezone.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Result {
    private String countryCode;
    private String stateCode;
    private String place;
    private String timezoneName;
    private String javaTimezoneID;
    private String latitudeAndLongitude;
    private String statusDescription;
    private String status;
    private String placeType;
    private String timeZoneOffset;
    private String daylightSavingOffset;
}
