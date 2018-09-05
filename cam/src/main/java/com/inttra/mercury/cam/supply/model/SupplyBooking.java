package com.inttra.mercury.cam.supply.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
public class SupplyBooking {
    private String bookingRequestId;

    private String supplyId;

    private String fFReferenceNumber;

    private String inttraReferenceNumber;

    private int bookedTeu;

    @JsonIgnore
    @DynamoDBIgnore
    public boolean isConfirmed() {
        return bookedTeu != 0;
    }
}
