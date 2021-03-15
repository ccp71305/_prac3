package com.inttra.mercury.visibility.model.containerEvent;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.converter.OffsetDateTimeTypeConverter;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.visibility.model.DateToEpochSecond;
import com.inttra.mercury.visibility.model.containerEvent.converters.ContainerEventEnrichedPropertiesConverter;
import com.inttra.mercury.visibility.model.containerEvent.converters.ContainerEventSubmissionConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBTable(tableName = "container_events_outbound")
public class ContainerEventOutbound implements DynamoDBRangeKey<String, Date> {
    public static final String TABLE_NAME = "container_events_outbound";

    @DynamoDBHashKey(attributeName = "ediId")
    private String ediId;

    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    @DynamoDBRangeKey(attributeName = "creationTimestamp")
    private Date creationTimestamp;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBAttribute
    private String inboundContainerEventId;

    

}
