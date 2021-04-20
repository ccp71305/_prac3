package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ContainerEventOutboundDao extends DynamoDBCrudRepository<ContainerEventOutbound, DynamoHashAndSortKey<String, Date>> {
    public static final long DAYS_BEFORE_EXPIRING = 3*365;

    @Inject
    public ContainerEventOutboundDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(ContainerEventOutbound.class)
                        .build()
        );
    }

    /**
     * Get outbound transactions where hash key = integrationProfileId) and sort key > creationTimestamp
     * @param integrationProfileFormatId Integration Profile Format Id
     * @param creationTimestamp Earliest create time stamp
     * @return List of rows to be sent as outbound transactions
     */
    public List<ContainerEventOutbound> getUnprocessedTransactions(Integer integrationProfileFormatId, Date creationTimestamp) {
        final Map<String, AttributeValue> expressionAttributeValues = new HashMap<>();
        expressionAttributeValues.put(":hashKeyValue", new AttributeValue().withS(String.valueOf(integrationProfileFormatId)));
        expressionAttributeValues.put(":sortKeyValue", new AttributeValue().withN(String.valueOf(creationTimestamp.getTime())));
        return query(null, expressionAttributeValues, "integrationProfileFormatId = :hashKeyValue and creationTimestamp > :sortKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
    }

    public ContainerEventOutbound createContainerEventOutbound(String integrationProfileFormatId,
                                                               Subscription subscription,
                                                               String inboundContainerEventId,
                                                               GISOutboundDetails gisOutboundDetails) {
        return ContainerEventOutbound.builder()
                .integrationProfileFormatId(integrationProfileFormatId)
                .inboundContainerEventId(inboundContainerEventId)
                .subscription(subscription)
                .gisOutboundDetails(gisOutboundDetails)
                .creationTimestamp(Date.from(LocalDateTime.now().toInstant(ZoneOffset.UTC)))
                .expiresOn(Date.from(LocalDateTime.now().plusDays(DAYS_BEFORE_EXPIRING).toInstant(ZoneOffset.UTC)))
                .build();
    }

    public  ContainerEventOutbound save(String integrationProfileFormatId,
                                        Subscription subscription,
                                        String inboundContainerEventId,
                                        GISOutboundDetails gisOutboundDetails) {
        ContainerEventOutbound containerEventOutbound = createContainerEventOutbound(
                integrationProfileFormatId,
                subscription,
                inboundContainerEventId,
                gisOutboundDetails
        );
        return save(containerEventOutbound);
    }
}

