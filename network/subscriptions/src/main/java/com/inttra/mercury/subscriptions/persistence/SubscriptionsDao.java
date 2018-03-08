package com.inttra.mercury.subscriptions.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoCompositeId;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.config.DynamoDBAccessConfig;
import com.inttra.mercury.dynamo.respository.config.EnableScanPermissions;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.SubscriptionId;

import java.util.List;

public class SubscriptionsDao extends DynamoDBCrudRepository<Subscription> {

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
                        .build()
                ).build()
        );
    }

    public List<Subscription> findSubscription(int inttraCompanyId, ModuleType moduleType, ContextCode contextCode) {
        // partial match sortKey using begins_with(contextCode)
        final DynamoCompositeId<String> id = new SubscriptionId(inttraCompanyId, moduleType, null, null);
        return queryWithQueryExpression(id.getHashKey(), contextCode.toString(), "hashKey = :hashKey and begins_with(sortKey, :sortKey)");
    }

    public List<Subscription> findSubscription(int inttraCompanyId, ModuleType moduleType) {
        // partial match sortKey using begins_with(contextCode)
        final DynamoCompositeId<String> id = new SubscriptionId(inttraCompanyId, moduleType, null, null);
        return queryWithQueryExpression(id.getHashKey(), "","hashKey = :hashKey and begins_with(sortKey, :sortKey)");
    }

    public void deleteSubscription(int inttraCompanyId, ContextCode contextCode) {
    }
}
