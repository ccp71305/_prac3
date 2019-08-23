package com.inttra.mercury.booking.carrierspotrates.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Surcharge_Per_Container {
    private float rate;
    private float rateusd;
    private long qty;
    private float amount;
    private float amountusd;
    private String currency;
    private RateBasis ratebasis;
    private RateType ratetype;
    private String chargecode;
    private String chargedescription;
}
