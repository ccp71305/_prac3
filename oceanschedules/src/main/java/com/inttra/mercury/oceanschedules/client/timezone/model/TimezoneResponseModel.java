package com.inttra.mercury.oceanschedules.client.timezone.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TimezoneResponseModel {
    private String countryCode;
    private String stateCode;
    private String place;
    private String placeType;
    private List<Result> result;
}
