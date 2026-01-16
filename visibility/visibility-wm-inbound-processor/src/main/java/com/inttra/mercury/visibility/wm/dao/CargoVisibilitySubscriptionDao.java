package com.inttra.mercury.visibility.wm.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.common.base.Strings;
import com.inttra.mercury.cargo.visibility.model.CargoVisibilitySubscription;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

@Slf4j
public class CargoVisibilitySubscriptionDao extends DynamoDBCrudRepository<CargoVisibilitySubscription, DynamoHashKey<String>> {

    @Inject
    public CargoVisibilitySubscriptionDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper, dynamoDBMapperConfig, DynamoRepositoryConfig.builder().domainType(CargoVisibilitySubscription.class).build());
    }

    /**
     * Load a CargoVisibilitySubscription by its primary key (id)
     *
     * @param id The primary key (hash key) of the subscription
     * @return Optional containing the subscription if found, empty otherwise
     */
    public Optional<CargoVisibilitySubscription> findById(String id) {
        if (Strings.isNullOrEmpty(id)) {
            log.info("id is null or empty");
            return Optional.empty();
        }

        try {
            CargoVisibilitySubscription subscription = dynamoDBMapper.load(CargoVisibilitySubscription.class, id);
            if (subscription != null) {
                log.debug("Found Cargo Visibility Subscription with id: {}", id);
                return Optional.of(subscription);
            } else {
                log.info("Could not find Cargo Visibility Subscription with id: {}", id);
                return Optional.empty();
            }
        } catch (Exception e) {
            log.error("Error loading Cargo Visibility Subscription with id: {}", id, e);
            return Optional.empty();
        }
    }
}
