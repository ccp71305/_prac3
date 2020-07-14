package com.inttra.mercury.vas.model.inttra;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.vas.model.inttra.constants.RateLevel;
import com.inttra.mercury.vas.model.inttra.constants.RateType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValueAddedServiceOffer {
    private String chargeCode;
    private String variantName;
    private String variantDescription;
    private boolean subscribable;
    private RateLevel rateLevel;
    private Integer quantity;
    private String currencyCode;
    private Double rate;
    private RateType rateType;
    private Double amount;
    private String taxCode;
    private Double taxRate;
    private String taxName;
    private String currencyName;
    private String termsAndConditionsUrl;
    private boolean termsAndConditionsValidationRequired;
    private String containerIsoCode;
}
