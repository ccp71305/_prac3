package com.inttra.mercury.rates.contract.model.spot.maersk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Price_Per_Container {


    @JsonProperty
    private String priceid;

    @JsonProperty
    private String containersizetype;

    @JsonProperty
    private String priceValidFromDate;

    @JsonProperty
    private Bas bas;

    @JsonProperty
    private List<Surcharge_Per_Container> surcharges_per_container;
}
