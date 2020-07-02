package com.inttra.mercury.vas.model.inttra;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
    private boolean bestSeller;
    private String contactEmail;
    private boolean featured;
    private String termsAndConditionsUrl;
    private boolean termsAndConditionsValidationRequired;
    private boolean subscribable;
    private String subscriptionMode;
    private String family;
    private Integer quantity;
    private String currencyCode;
    private Double rate;
    private Double amount;
    private String taxCode;
    private Double taxRate;
    private String taxName;
    private String currencyName;
    private String containerIsoCode;
}
