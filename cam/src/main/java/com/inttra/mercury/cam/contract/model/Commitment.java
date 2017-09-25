package com.inttra.mercury.cam.contract.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.cam.core.model.RateType;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
public class Commitment {

    @JsonProperty(value = "rateType")
    @DynamoDBTypeConvertedEnum
    private RateType rateType;

    @JsonProperty(value = "mqcsInTEUs")
    private int mqcsInTEUs;

    @JsonProperty(value = "accountName")
    private String accountName;
}
