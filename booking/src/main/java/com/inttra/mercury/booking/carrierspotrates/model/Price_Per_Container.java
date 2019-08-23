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

public class Price_Per_Container {

    private String priceid;
    private String containersizetype;
    private String priceValidFromDate;
    private Bas bas;
    private List<Surcharge_Per_Container> surcharges_per_container;
}
