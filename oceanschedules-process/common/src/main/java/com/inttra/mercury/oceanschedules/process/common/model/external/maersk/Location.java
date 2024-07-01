package com.inttra.mercury.oceanschedules.process.common.model.external.maersk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Location {
    @JsonProperty("carrierCityGeoID")
    private String carrierCityGeoId;
    @JsonProperty("UNLocationCode")
    private String unLocationCode;
    private String countryCode;
    private String cityName;
    @JsonProperty("UNRegionCode")
    private String unRegionCode;
    @JsonProperty("carrierSiteGeoID")
    private String carrierSiteGeoId;
    private String locationType;
    private String locationName;
    private String siteUNLocationCode;
    private String cityUNLocationCode;
}
