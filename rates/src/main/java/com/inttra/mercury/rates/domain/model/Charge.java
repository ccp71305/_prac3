package com.inttra.mercury.rates.domain.model;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class Charge {
    private String name;
    private String code;
    private Money cost;
    private boolean isIncluded;
    private boolean isApplicable;
    private String rateBasis;
    private double fxRate;
    private Money baseCurrencyCost;
}
