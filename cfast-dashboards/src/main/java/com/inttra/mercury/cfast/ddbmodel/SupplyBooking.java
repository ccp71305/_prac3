package com.inttra.mercury.cfast.ddbmodel;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@DynamoDBDocument
public class SupplyBooking {
    private String supplyId;

    private String fFReferenceNumber;

    private String inttraReferenceNumber;

    private int bookedTeu;
}
