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

import java.util.Collections;
import java.util.List;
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
            CargoVisibilitySubscription subscription = dynamoDBMapper.load(CargoVisibilitySubscription.class, id.toLowerCase());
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

    /**
     * Find a CargoVisibilitySubscription by its subscriptionReference.
     * Queries the subscriptionReference-index GSI to retrieve the hash key(s),
     * then loads the full object by its primary key (id).
     *
     * @param subscriptionReference The subscription reference to search for
     * @return Optional containing the subscription if found, empty otherwise
     */
    public Optional<CargoVisibilitySubscription> findBySubscriptionReference(String subscriptionReference) {
        if (Strings.isNullOrEmpty(subscriptionReference)) {
            log.info("subscriptionReference is null or empty");
            return Optional.empty();
        }

        List<CargoVisibilitySubscription> indexResults = new java.util.ArrayList<>(
                Optional.ofNullable(findBySubscriptionReferenceFromIndex(subscriptionReference))
                        .orElse(Collections.emptyList())
        );
        if (indexResults.isEmpty()) {
            log.info("Could not find any Cargo Visibility Subscriptions for subscriptionReference: {}", subscriptionReference);
            return Optional.empty();
        }

        List<CargoVisibilitySubscription> fullSubscriptions = indexResults.stream()
                .map(keyObj -> Optional.ofNullable(dynamoDBMapper.load(CargoVisibilitySubscription.class, keyObj.getHashKey())))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));

        if (fullSubscriptions.isEmpty()) {
            log.info("Could not load any full Cargo Visibility Subscription objects for subscriptionReference: {}", subscriptionReference);
            return Optional.empty();
        }

        CargoVisibilitySubscription.sortByModifiedOnDesc(fullSubscriptions);
        return Optional.of(fullSubscriptions.get(0));
    }

    /**
     * Query the subscriptionReference-index GSI to retrieve subscription key objects.
     *
     * @param subscriptionReference The subscription reference to query
     * @return List of subscription key objects (containing only projected attributes from the GSI)
     */
    List<CargoVisibilitySubscription> findBySubscriptionReferenceFromIndex(String subscriptionReference) {
        String trimmedSubscriptionReference = subscriptionReference == null ? null : subscriptionReference.trim();

        if (Strings.isNullOrEmpty(trimmedSubscriptionReference)) {
            log.warn("Cannot query GSI with null/empty subscriptionReference: {}", subscriptionReference);
            return Collections.emptyList();
        }

        return query(CargoVisibilitySubscription.SUBSCRIPTION_REFERENCE_INDEX, trimmedSubscriptionReference.toLowerCase(),
                null, "subscriptionReference = :hashKeyValue");
    }
}
