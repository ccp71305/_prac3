package com.inttra.mercury.cam.contract.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cam.core.model.RateType;
import io.dropwizard.validation.ValidationMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
public class Commitment {
    @NotNull
    @DynamoDBTypeConvertedEnum
    private RateType rateType;

    @Min(1)
    private int mqcsInTEUs;

    private Integer accountId;

    private String accountName;

    @JsonIgnore
    @DynamoDBIgnore
    @ValidationMethod(message = "accountId is required for rate type of NAC")
    public boolean isAccountIdSetForNAC() {
        return !(RateType.NAC == rateType && accountId == null);
    }

    @JsonIgnore
    @DynamoDBIgnore
    @ValidationMethod(message = "accountName is required for rate type of NAC")
    public boolean isAccountNameSetForNAC() {
        return !(RateType.NAC == rateType && accountName == null);
    }
}
