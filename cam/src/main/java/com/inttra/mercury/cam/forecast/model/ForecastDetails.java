package com.inttra.mercury.cam.forecast.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.Data;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import java.util.List;

@Data
@DynamoDBDocument
public class ForecastDetails {
    /**
     * Customer participant id chosen from connections. Required
     */
    @Min(1)
    private int customerParticipantId;

    @Valid
    private Seaport portOfLoad;

    @Valid
    private Seaport porOfDischarge;

    /**
     * Container Type unique code. Required
     */
    @NotBlank
    private String containerType;
    private String comments;

    @DynamoDBAttribute(attributeName = "allocationPreferences")
    private List<AllocationPreference> allocationPreferences;
}
