package com.inttra.mercury.booking.carrierspotrates.model.maersk;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
