package com.inttra.mercury.vas.model.inttra;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValueAddedServiceOffer {
    private String scac;
    private String chargeCode;
    private String variantName;
    private String variantDescription;
    private String productName;
    private String productDescription;
    private String productShortDescription;
    private String productMainImageUrl;
    private String productFlyerUrl;
    private boolean bestSeller;
    private String contactEmail;
    private boolean featured;
    private String termsAndConditionsUrl;
    private boolean termsAndConditionsValidationRequired;
    private boolean subscribable;
    private String subscriptionMode;
    private String family;
}
