package com.inttra.mercury.registration.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDBDocument
public class MessageLog {

    private int version;

    private String message;

    private String loggedById;

    private String loggedByName;

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonSerialize(using = OffsetDateTimeTypeConverter.class)
    private OffsetDateTime loggedOn;
}
