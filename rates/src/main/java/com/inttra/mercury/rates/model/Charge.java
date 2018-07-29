package com.inttra.mercury.rates.model;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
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

    @JsonProperty(value="Name")
    private String name;

    @JsonProperty(value="Code")
    private String code;

    @JsonProperty(value="Cost")
    private double cost;

    @JsonProperty(value="IsIncluded")
    private boolean isIncluded;

    @JsonProperty(value="IsApplicable")
    private boolean isApplicable;

    @JsonProperty(value="CurrencyCode")
    @DynamoDBTypeConvertedEnum
    private RateBasisType rateBasis;


    @DynamoDBTypeConvertedEnum
    private CurrencyCodeType currencyCode;
}
