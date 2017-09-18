package com.inttra.mercury.cam.forecast.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.Data;

import java.util.List;

@Data
@DynamoDBDocument
public class ForecastDetails {
    private int customerParticipantId;
    private Seaport portOfLoad;
    private Seaport porOfDischarge;
    private String containerType;
    private String comments;

    @DynamoDBAttribute(attributeName = "allocationPreferences")
    private List<AllocationPreference> allocationPreferences;
}
