package com.inttra.mercury.booking.carrierspotrates.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Vessel {

    @JsonProperty
    private String offerId;

    @JsonProperty
    private String productCode;

    @JsonProperty
    private String code;

    @JsonProperty
    private String name;

    @JsonProperty
    private String longName;

    @JsonProperty
    private String flagCode;

    @JsonProperty
    private String flagName;

    @JsonProperty
    private String imoNumber;
    @JsonProperty

    private String buildYear;

    @JsonProperty
    private String callSign;

    @JsonProperty
    private long capacityTEU;

    @JsonProperty
    private String vesselClass;
}
