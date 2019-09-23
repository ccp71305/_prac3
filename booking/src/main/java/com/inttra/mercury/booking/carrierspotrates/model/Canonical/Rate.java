package com.inttra.mercury.booking.carrierspotrates.model.Canonical;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.carrierspotrates.model.RateBasis;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Rate {

    @JsonProperty
    private String chargeName;

    @JsonProperty
    private float rate;

    @JsonProperty
    private long qty;

    @JsonProperty
    private float amount;

    @JsonProperty
    private String currency;

    @JsonProperty
    private RateBasis rateBasis;

    @JsonProperty
    private String rateType;

    @JsonProperty
    private List<Rate> surCharges;
}
