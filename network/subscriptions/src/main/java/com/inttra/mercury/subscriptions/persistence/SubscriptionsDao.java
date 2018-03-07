package com.inttra.mercury.subscriptions.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.config.DynamoDBAccessConfig;
import com.inttra.mercury.dynamo.respository.config.EnableScanPermissions;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.Subscription;

import java.util.List;

public class SubscriptionsDao extends DynamoDBCrudRepository<Subscription> {


    @Inject
    public SubscriptionsDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
            dynamoDBMapperConfig,
            DynamoDBAccessConfig
                .builder()
                .domainType(Subscription.class)
                .isRangeKeyAware(true)
                .enableScanPermissions(
                    EnableScanPermissions
                        .builder()
                        .isFindAllUnpaginatedScanEnabled(true)
                        .build()
                )
                .build());
    }

    public List<Subscription> find(String id) {
        return null;
    }

    public Subscription getSubscription(int inttraCompanyId, ContextCode contextCode) {
        return null;
    }

    public void deleteSubscription(int inttraCompanyId, ContextCode contextCode) {
    }
}
