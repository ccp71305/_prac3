package com.inttra.mercury.cam.forecast.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.model.RateType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AllocationPreference {
    
    @NotNull
    @DynamoDBTypeConvertedEnum
    private RateType rateType;

    /**
     * Carrier Participant Id. Required
     */
    private Integer carrierParticipantId;
    private String carrierName;

    /**
     * Contract unique Id. Required
     */
    private String contractId;
    private String contractNumber;
    @DynamoDBIgnore
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate contractFrom;
    @DynamoDBIgnore
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate contractUntil;

    /**
     * Carrier Service Id. Required
     */
    private Integer serviceId;
    private String serviceName;
}
