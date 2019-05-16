package com.inttra.mercury.cam.bookingnotice.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.inttra.mercury.cam.core.converter.LocalDateTimeConverters;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
public class FirstMainCarriage {
    private String portOfLoadUNLoc;
    @DynamoDBTypeConverted(converter = LocalDateTimeConverters.ExternalBookingTimeConverter.class)
    private LocalDateTime estimatedDepartureDateTimeUTC;
    private String vesselName;
    private String lloydsCode;
    private String voyageNumber;
    private String serviceName;
}
