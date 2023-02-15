package com.inttra.mercury.oceanschedules.client.external.maersk.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MaerskLocation {
    String countryCode;
    String countryName;
    String cityName;
    String locationType;
    String locationName;
    String carrierGeoID;
    @JsonProperty("UNLocationCode")
    String unLocationCode;
    @JsonProperty("UNRegionCode")
    String umRegionCode;
    @JsonProperty("UNRegionName")
    String unRegionName;
}
