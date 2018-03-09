package com.inttra.mercury.subscriptions.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.config.DynamoDBAccessConfig;
import com.inttra.mercury.dynamo.respository.config.EnableScanPermissions;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionId;

public class SubscriptionsDao extends DynamoDBCrudRepository<Subscription, SubscriptionId> {

    @Inject
    public SubscriptionsDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
            dynamoDBMapperConfig,
            DynamoDBAccessConfig
                .builder()
                .domainType(Subscription.class)
                .enableScanPermissions(
                    EnableScanPermissions
                        .builder()
                        .isFindAllUnpaginatedScanEnabled(true)
                        .isCountUnpaginatedScanEnabled(true)
                        .build()
                ).build()
        );
    }
}
