package com.inttra.mercury.rates.commons.domain.model;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@ApiModel(value = "Charge", description = "Represents single charge")
public class CanonicalCharge {
    @ApiModelProperty(value = "Charge name", example = "Basic Ocean Freight")
    private String name;

    @ApiModelProperty(value = "Charge code", example = "BAS")
    private String code;

    @ApiModelProperty(value = "Charge cost as combination of amount and currency. Optional for included charges.")
    private Money cost;

    @ApiModelProperty(value = "Percentage from base rate. Optional")
    private Percentage percentage;

    @ApiModelProperty(value = "Defines if charge's cost is included in base charge")
    private boolean isIncluded;

    @ApiModelProperty(value = "If applicable and included, then the cost of the charge will be summed to total cost of the rate")
    private boolean isApplicable;

    @ApiModelProperty(value = "Rate basis of charge, e.g. per container, per ton, etc.",
            allowableValues = "PER_CONTAINER, PER_DOCUMENT, PER_TON, PER_OCEAN_FREIGHT")
    private String rateBasis;

    @ApiModelProperty(value = "USD-based fx rate for the charge cost currency")
    @EnrichedOnOutbound
    private double fxRate;

    @EnrichedOnOutbound
    @ApiModelProperty(value = "Calculated cost in base currency (USD)")
    private Money baseCurrencyCost;
}
