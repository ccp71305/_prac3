package com.inttra.mercury.cam.forecast.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.cam.core.model.RateType;
import lombok.Data;

@Data
@DynamoDBDocument
public class AllocationPreference {
    @DynamoDBTypeConvertedEnum
    private RateType rateType;

    private int carrierParticipantId;
    private String carrierName;

    private String contractId; //TODO: change to int once unique int id implemented
    private String contractNumber;

    private int serviceId;
    private String serviceName;
}
