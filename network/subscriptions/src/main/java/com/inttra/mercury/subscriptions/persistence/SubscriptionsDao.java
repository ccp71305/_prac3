package com.inttra.mercury.subscriptions.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.WithDynamoHashKey;
import com.inttra.mercury.subscriptions.model.Subscription;

public class SubscriptionsDao extends DynamoDBCrudRepository<Subscription, WithDynamoHashKey<String>> {

    @Inject
    public SubscriptionsDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
            dynamoDBMapperConfig,
            DynamoRepositoryConfig
                .builder()
                .domainType(Subscription.class)
                .isFindAllUnpaginatedScanEnabled(true)
                .isCountUnpaginatedScanEnabled(true)
                .build()
        );
    }
}
