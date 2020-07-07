package com.inttra.mercury.vas.model.inttra;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValueAddedServiceProduct {
    private String scac;
    private String family;
    private String name;
    private String description;
    private String shortDescription;
    private String mainImageUrl;
    private String flyerUrl;
    private boolean bestSeller;
    private String contactEmail;
    private boolean featured;
    private String termsAndConditionsUrl;
    private boolean termsAndConditionsValidationRequired;
    private List<ValueAddedServiceOffer> valueAddedServiceOffers;
}
