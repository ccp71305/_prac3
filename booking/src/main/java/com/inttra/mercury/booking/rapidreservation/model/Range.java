package com.inttra.mercury.booking.rapidreservation.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Slf4j
@Builder
@DynamoDBDocument
public class Range {

    @DynamoDBAttribute
    private String rangeId;

    @DynamoDBAttribute
    private Long startingValue;

    @DynamoDBAttribute
    private Long endingValue;

    @DynamoDBAttribute
    private boolean isActive;

}
