package com.inttra.mercury.cam.bookingnotice.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class FirstMainCarriage {
    private String portOfLoadUNLoc;
    private String estimatedDepartureDateTimeUTC;
    private String vesselName;
    private String lloydsCode;
    private String voyageNumber;
    private String serviceName;
}
