package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeTypeConverter;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;

import java.time.OffsetDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDbBean
public class MessageLog {

    private int version;

    private String message;

    private String loggedById;

    private String loggedByName;
    
    @JsonSerialize(using = OffsetDateTimeSerializer.class)
    private OffsetDateTime loggedOn;
    
    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    public OffsetDateTime getLoggedOn() {
        return loggedOn;
    }
}
