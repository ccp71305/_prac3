package com.inttra.mercury.visibility.common.model.containerEvent;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.converter.OffsetDateTimeTypeConverter;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.visibility.common.model.DateToEpochSecond;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.ContainerEventEnrichedPropertiesConverter;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.ContainerEventSubmissionConverter;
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
@DynamoDBTable(tableName = "container_events")
public class ContainerEvent implements DynamoHashKey<String> {
    @DynamoDBHashKey(attributeName = "id")
    private String hashKey;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = ContainerEventSubmissionConverter.class)
    private ContainerEventSubmission containerEventSubmission;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = ContainerEventEnrichedPropertiesConverter.class)
    private ContainerEventEnrichedProperties enrichedProperties;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime lastModifiedDateUtc;

    @DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ", timezone = "UTC")
    private OffsetDateTime createdDate;
}
