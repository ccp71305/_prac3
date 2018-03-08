package com.inttra.mercury.subscriptions.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoCompositeId;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoDBId;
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

    /**
     * Match hashKey and sortKey that begins_with contextCode
     */
    public List<Subscription> findSubscription(int inttraCompanyId, ModuleType moduleType, ContextCode contextCode) {
        final SubscriptionId id = new SubscriptionId(inttraCompanyId, moduleType, contextCode, null);
        return queryWithQueryExpression(
            id.getHashKey(),
            id.getContextCodeMatcher(),
            "hashKey = :hashKey and begins_with(sortKey, :sortKey)");
    }

    /**
     * Match with only hashKey
     */
    public List<Subscription> findSubscription(int inttraCompanyId, ModuleType moduleType) {
        final DynamoCompositeId<String> id = new SubscriptionId(inttraCompanyId, moduleType, null, null);
        return queryWithQueryExpression(
            id.getHashKey(),
            DynamoDBId.SORT_KEY_PREFIX,
            "hashKey = :hashKey and begins_with(sortKey, :sortKey)");
    }

    /**
     * Match hashKey and sortKey that begins_with contextCode
     */
    public void deleteSubscription(int inttraCompanyId, ModuleType moduleType, ContextCode contextCode) {
        List<Subscription> subscriptions = this.findSubscription(inttraCompanyId, moduleType, contextCode);
        this.delete(subscriptions);
    }

    /**
     * Match with only hashKey
     */
    public void deleteSubscription(int inttraCompanyId, ModuleType moduleType) {
        List<Subscription> subscriptions = this.findSubscription(inttraCompanyId, moduleType);
        this.delete(subscriptions);
    }
}
