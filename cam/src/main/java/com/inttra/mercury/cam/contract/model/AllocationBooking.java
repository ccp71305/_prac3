package com.inttra.mercury.cam.contract.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBDocument
@EqualsAndHashCode(of = {"allocationId"})
public class AllocationBooking {
    private String matchId;

    private String bookingRequestId;

    private String allocationId;

    private String fFReferenceNumber;

    private String inttraReferenceNumber;

    private int bookedTeu;

    @JsonIgnore
    @DynamoDBIgnore
    public boolean isConfirmed() {
        return bookedTeu != 0;
    }
}
