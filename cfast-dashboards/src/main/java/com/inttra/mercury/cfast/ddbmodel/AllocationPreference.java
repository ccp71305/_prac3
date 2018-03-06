package com.inttra.mercury.cfast.ddbmodel;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AllocationPreference {
    @DynamoDBTypeConvertedEnum
    private RateType rateType;
    private Integer carrierParticipantId;
    private String carrierName;
    private String contractId;
    private String contractNumber;
    private Integer serviceId;
    private String serviceName;
}
