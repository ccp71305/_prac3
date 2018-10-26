package com.inttra.mercury.subscriptions.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.google.inject.Inject;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import java.util.List;
import java.util.stream.Collectors;

public class SubscriptionsDao extends DynamoDBCrudRepository<Subscription, DynamoHashKey<String>> {

    @Inject
    public SubscriptionsDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
            dynamoDBMapperConfig,
            DynamoRepositoryConfig
                .builder()
                .domainType(Subscription.class)
                .build()
        );
    }

    public List<Subscription> findAll(ModuleType moduleType) {
        List<Subscription> subscriptions = query(Subscription.SUBSCRIPTION_COMPANY_ID_MODULE_INDEX,
            moduleType.name(), null, "moduleType = :hashKeyValue");
        return subscriptions
            .stream()
            .map(s -> findOne(s).orElse(null))
            .collect(Collectors.toList());
    }

    public List<Subscription> findByModuleAndCompanyId(ModuleType moduleType, int companyId, boolean includeInActive) {
        List<Subscription> subscriptions = query(Subscription.SUBSCRIPTION_COMPANY_ID_MODULE_INDEX,
            new AttributeValue().withS(moduleType.name()), new AttributeValue().withN(String.valueOf(companyId)),
            "moduleType = :hashKeyValue and inttraCompanyId = :sortKeyValue");

        if(includeInActive) {
            return subscriptions
                .stream()
                .map(s -> findOne(s).orElse(null))
                .collect(Collectors.toList());
        }
        return subscriptions
            .stream()
            .map(s -> findOne(s).orElse(null))
            .filter(s -> s != null && s.getActiveFlag()) // get only Active Subscriptions.
            .collect(Collectors.toList());

    }
}
