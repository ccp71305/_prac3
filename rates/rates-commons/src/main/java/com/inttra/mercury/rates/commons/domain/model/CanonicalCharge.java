package com.inttra.mercury.rates.commons.domain.model;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class CanonicalCharge {
    private String name;
    private String code;
    private Money cost;
    private Percentage percentage;
    private boolean isIncluded;
    private boolean isApplicable;
    private String rateBasis;

    @EnrichedOnOutbound
    private double fxRate;
    @EnrichedOnOutbound
    private Money baseCurrencyCost;
}
