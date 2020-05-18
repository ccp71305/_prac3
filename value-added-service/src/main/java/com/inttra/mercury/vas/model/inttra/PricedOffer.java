package com.inttra.mercury.vas.model.inttra;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class PricedOffer extends ValueAddedServiceOffer {
    private Integer quantity;
    private String currencyCode;
    private Double rate;
    private Double amount;
    private String taxCode;
    private Double taxRate;
    private String taxName;
    private String currencyName;
}
