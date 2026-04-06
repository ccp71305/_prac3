package com.inttra.mercury.booking.model.Common.Artifacts;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValueAddedServiceOffer {
    private String chargeCode;
    private String variantName;
    private String variantDescription;
    private String subscriptionMode;
    private Integer quantity;
    private String containerIsoCode;
    private String containerDescription;
    private String currencyCode;
    private Double totalAmount;
    private String productName;
    private String carrierUniqueResponseId;
}
