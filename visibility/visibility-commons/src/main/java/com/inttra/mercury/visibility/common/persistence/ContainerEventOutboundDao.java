package com.inttra.mercury.visibility.common.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

public class ContainerEventOutboundDao extends DynamoDBCrudRepository<ContainerEventOutbound, DynamoHashAndSortKey<String, String>> {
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
     * NOTE: sort_key is a composite of "unix timestamp"_"inbound container event hash key"
     * To ignore _"inbound container event hash key" from the query, append "_g" to the creationTimestamp
     * This will functionally ignore the trailing hash key
     * @param integrationProfileFormatId Integration Profile Format Id
     * @param creationTimestamp Earliest create time stamp
     * @return List of rows to be sent as outbound transactions
     */
    public List<ContainerEventOutbound> getUnprocessedTransactions(Integer integrationProfileFormatId, Date creationTimestamp) {
        String ipfId = String.valueOf(integrationProfileFormatId);
        String dateAsString = String.valueOf(creationTimestamp.getTime()) + "_g";
        return query(null, ipfId, dateAsString,"integrationProfileFormatId = :hashKeyValue and sequenceNumber > :sortKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
    }

    public ContainerEventOutbound createContainerEventOutbound(String integrationProfileFormatId,
                                                               Subscription subscription,
                                                               String inboundContainerEventId,
                                                               GISOutboundDetails gisOutboundDetails) {
        Instant now = Instant.now();
        return ContainerEventOutbound.builder()
                .integrationProfileFormatId(integrationProfileFormatId)
                .inboundContainerEventId(inboundContainerEventId)
                .subscription(subscription)
                .gisOutboundDetails(gisOutboundDetails)
                .sequenceNumber(Date.from(now).getTime() + "_" + inboundContainerEventId)
                .expiresOn(Date.from(now.plus(DAYS_BEFORE_EXPIRING, ChronoUnit.DAYS)))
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

