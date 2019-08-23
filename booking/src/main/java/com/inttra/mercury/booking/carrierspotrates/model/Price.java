package com.inttra.mercury.booking.carrierspotrates.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor

public class Price {

    private List<Surcharge_Per_Doc> surcharges_per_doc;
    private List<Price_Per_Container> prices_per_container;
    private long total;
    private long totalbas;

}
