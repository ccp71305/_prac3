package com.inttra.mercury.booking.carrierspotrates.model.maersk;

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
public class Price {

    @JsonProperty
    private List<Surcharge_Per_Doc> surcharges_per_doc;

    @JsonProperty
    private List<Price_Per_Container> prices_per_container;

    @JsonProperty
    private long total;

    @JsonProperty
    private long totalbas;

}
