package com.inttra.mercury.visibility.common.model.containerEvent;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.model.DateToEpochSecond;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.DateToEpochMilliSecond;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.GISOutboundDetailsConverter;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.SubscriptionConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBTable(tableName = "container_events_outbound")
public class ContainerEventOutbound implements DynamoHashAndSortKey<String, Date> {
    public static final String CONTAINER_EVENTS_OUTBOUND_TABLE_NAME = "container_events_outbound";

    @DynamoDBHashKey(attributeName = "integrationProfileFormatId")
    private String integrationProfileFormatId;

    @DynamoDBTypeConverted(converter = DateToEpochMilliSecond.class)
    @DynamoDBRangeKey(attributeName = "creationTimestamp")
    private Date creationTimestamp;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = SubscriptionConverter.class)
    private Subscription subscription;

    @DynamoDBAttribute
    private String inboundContainerEventId;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = GISOutboundDetailsConverter.class)
    private GISOutboundDetails gisOutboundDetails;

    @Override
    @JsonIgnore
    public String getHashKey() {
        return getIntegrationProfileFormatId();
    }

    @Override
    public void setHashKey(String hashKey) {
        setIntegrationProfileFormatId(hashKey);
    }

    @Override
    @JsonIgnore
    public Date getSortKey() {
        return getCreationTimestamp();
    }

    @Override
    public void setSortKey(Date sortKey) {
        setCreationTimestamp(sortKey);
    }
}
