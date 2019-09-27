package com.inttra.mercury.booking.carrierspotrates.model.maersk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Location {

    @JsonProperty
    private String siteGeoId;

    @JsonProperty
    private String siteName;

    @JsonProperty
    private String rkstCode;

    @JsonProperty
    private String date;

    @JsonProperty
    private String time;
}
