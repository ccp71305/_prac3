package com.inttra.mercury.booking.carrierspotrates.model.canonical;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PriceLineItem {

    @JsonProperty
    private String chargeType;

    @JsonProperty
    private String rateType;

    @JsonProperty
    private String chargeName;

    @JsonProperty
    private double unitRate;

    @JsonProperty
    private double unitRateInUSD;

    @JsonProperty
    private int quantity;

    @JsonProperty
    private double totalAmount;

    @JsonProperty
    private double totalAmountInUSD;

    @JsonProperty
    private String originCurrency;
}
