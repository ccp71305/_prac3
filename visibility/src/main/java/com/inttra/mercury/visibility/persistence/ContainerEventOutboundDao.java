package com.inttra.mercury.visibility.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventOutbound;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import java.util.UUID;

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

    // find using ediID
    public List<ContainerEventOutbound> findByEdiId(String ediId) {
        return query(ediId, "ediId = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
    }

    public  ContainerEventOutbound save(String integrationProfileId,
                                        String integrationProfileFormatId,
                                        Subscription subscription,
                                        String inboundContainerEventId) {
        ContainerEventOutbound containerEventOutbound = ContainerEventOutbound.builder()
                .integrationProfileId(integrationProfileId)
                .integrationProfileFormatId(integrationProfileFormatId)
                .inboundContainerEventId(inboundContainerEventId)
                .subscription(subscription)
                .creationTimestamp(Date.from(LocalDateTime.now().toInstant(ZoneOffset.UTC)))
                .expiresOn(Date.from(LocalDateTime.now().plusDays(DAYS_BEFORE_EXPIRING).toInstant(ZoneOffset.UTC)))
                .id(UUID.randomUUID().toString())
                .build();
        return save(containerEventOutbound);
    }

}

