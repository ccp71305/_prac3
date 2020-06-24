package com.inttra.mercury.vas.model.cma;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.vas.model.cma.constants.SubscriptionMode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductVas {
    private String chargeCode;
    private String productName;
    private String productDescription;
    private String variantName;
    private String variantDescription;
    private String productShortDescription;

    @JsonProperty("productMainImage")
    private String productMainImageUrl;

    @JsonProperty("productFlyer")
    private String productFlyerUrl;
    private boolean bestSeller;
    private String contactEmail;
    private boolean featured;

    @JsonProperty("termsAndConditions")
    private String termsAndConditionsUrl;

    private boolean termsAndConditionsValidationRequired;
    private boolean subscribable;
    private SubscriptionMode subscriptionMode;
    private String family;
}
