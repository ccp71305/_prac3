package com.inttra.mercury.cam.forecast.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.cam.core.model.RateType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class AllocationPreference {
    
    @NotNull
    @DynamoDBTypeConvertedEnum
    private RateType rateType;

    /**
     * Carrier Participant Id. Required
     */
    private int carrierParticipantId;
    private String carrierName;

    /**
     * Contract unique Id. Required
     */
    private String contractId;
    private String contractNumber;

    /**
     * Carrier Service Id. Required
     */
    private int serviceId;
    private String serviceName;
}
