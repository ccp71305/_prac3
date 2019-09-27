package com.inttra.mercury.booking.carrierspotrates.model.canonical;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Price {

    @JsonProperty
    private String priceId;

    @JsonProperty
    private String containerType;

    @JsonProperty
    private Date priceValidFromDate;

    @JsonProperty
    private List<PriceLineItem> priceLineItems;

    @JsonProperty
    private long totalPriceUSD;

    @JsonProperty
    private long totalBaseOceanFreightPriceUSD;
}
