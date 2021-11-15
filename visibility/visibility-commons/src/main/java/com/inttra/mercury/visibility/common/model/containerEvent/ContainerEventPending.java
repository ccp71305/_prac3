package com.inttra.mercury.visibility.common.model.containerEvent;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.visibility.common.model.DateToEpochSecond;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.DateToIso8601;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBTable(tableName = "container_events_pending")
public class ContainerEventPending implements DynamoHashAndSortKey<String, String> {
    public static final String CONTAINER_EVENTS_PENDING_TABLE_NAME = "container_events_pending";

    @DynamoDBIgnore
    @DynamoDBTypeConverted(converter = DateToIso8601.class)
    private LocalDate createDate;

    @DynamoDBIgnore
    private String inboundContainerEventId;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @Override
    @JsonIgnore
    @DynamoDBHashKey
    @DynamoDBAttribute(attributeName = "createDate")
    public String getHashKey() {
        return this.createDate.toString();
    }

    @Override
    public void setHashKey(String hashKey) {
        this.createDate = LocalDate.parse(hashKey);
    }

    @Override
    @JsonIgnore
    @DynamoDBRangeKey
    @DynamoDBAttribute(attributeName = "inboundContainerEventId")
    public String getSortKey() {
        return this.inboundContainerEventId;
    }

    @Override
    public void setSortKey(String sortKey) {
        this.inboundContainerEventId = sortKey;
    }
}
