package com.inttra.mercury.booking.carrierspotrates.model.mearsk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Surcharge_Per_Container {

    @JsonProperty
    private float rate;

    @JsonProperty
    private float rateusd;

    @JsonProperty
    private long qty;

    @JsonProperty
    private float amount;

    @JsonProperty
    private float amountusd;

    @JsonProperty
    private String currency;

    @JsonProperty
    private RateBasis ratebasis;

    @JsonProperty
    private String ratetype;

    @JsonProperty
    private String chargecode;

    @JsonProperty
    private String chargedescription;
}
