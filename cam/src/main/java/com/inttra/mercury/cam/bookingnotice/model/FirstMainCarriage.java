package com.inttra.mercury.cam.bookingnotice.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.inttra.mercury.cam.core.converter.LocalDateTimeTypeConverter;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class FirstMainCarriage {
    private String portOfLoadUNLoc;
    @DynamoDBTypeConverted(converter = LocalDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime estimatedDepartureDateTimeUTC;
    private String vesselName;
    private String lloydsCode;
    private String voyageNumber;
    private String serviceName;
}
