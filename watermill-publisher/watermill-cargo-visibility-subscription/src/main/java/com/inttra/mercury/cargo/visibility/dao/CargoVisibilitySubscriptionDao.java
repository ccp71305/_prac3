package com.inttra.mercury.cargo.visibility.dao;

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

    public Optional<CargoVisibilitySubscription> findLatestSubscriptionByBookingNumber(String bookingNumber, String carrierScac) {

        if (Strings.isNullOrEmpty(bookingNumber)) {
            log.info("bookingNumber is null or empty");
            return Optional.empty();
        }

        List<CargoVisibilitySubscription> inttraRefIdxBkDetails = new java.util.ArrayList<>(
                Optional.ofNullable(findByBookingNumberFromIndex(bookingNumber, carrierScac)).orElse(Collections.emptyList())
        );
        if (inttraRefIdxBkDetails.isEmpty()) {
            log.info("Could not find any Cargo Visibility Subscriptions for booking number: {}", bookingNumber);
            return Optional.empty();
        }

        List<CargoVisibilitySubscription> fullSubscriptions = inttraRefIdxBkDetails.stream()
                .map(keyObj -> Optional.ofNullable(dynamoDBMapper.load(CargoVisibilitySubscription.class, keyObj.getHashKey())))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));

        if (fullSubscriptions.isEmpty()) {
            log.info("Could not load any full Cargo Visibility Subscription objects for booking number: {}", bookingNumber);
            return Optional.empty();
        }

        CargoVisibilitySubscription.sortByModifiedOnDesc(fullSubscriptions);
        return Optional.of(fullSubscriptions.get(0));
    }


    List<CargoVisibilitySubscription> findByBookingNumberFromIndex(String bookingNumber,String carrierScac) {
        String trimmedBookingNumber = bookingNumber == null ? null : bookingNumber.trim();
        String trimmedCarrierScac = carrierScac == null ? null : carrierScac.trim();

        if (Strings.isNullOrEmpty(trimmedBookingNumber) || Strings.isNullOrEmpty(trimmedCarrierScac)) {
            log.warn("Cannot query GSI with null/empty key. bookingNumber: {}, carrierScac: {}",
                    bookingNumber, carrierScac);
            return Collections.emptyList();
        }

        return query(CargoVisibilitySubscription.BOOKING_NUMBER_CARRIER_SCAC_INDEX, trimmedBookingNumber,
                trimmedCarrierScac, "carrierBookingNumber = :hashKeyValue AND carrierScac = :sortKeyValue");
    }
}
