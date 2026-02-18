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

    /**
     * Find latest subscription by bill of lading number and carrier SCAC
     *
     * @param billOfLadingNumber Bill of lading number
     * @param carrierScac        Carrier SCAC code
     * @return Latest subscription matching criteria
     */
    public Optional<CargoVisibilitySubscription> findLatestSubscriptionByBillOfLading(String billOfLadingNumber, String carrierScac) {

        if (Strings.isNullOrEmpty(billOfLadingNumber)) {
            log.info("billOfLadingNumber is null or empty");
            return Optional.empty();
        }

        List<CargoVisibilitySubscription> bolIdxDetails = new java.util.ArrayList<>(
                Optional.ofNullable(findByBillOfLadingFromIndex(billOfLadingNumber, carrierScac)).orElse(Collections.emptyList())
        );
        if (bolIdxDetails.isEmpty()) {
            log.info("Could not find any Cargo Visibility Subscriptions for bill of lading: {}", billOfLadingNumber);
            return Optional.empty();
        }

        List<CargoVisibilitySubscription> fullSubscriptions = bolIdxDetails.stream()
                .map(keyObj -> Optional.ofNullable(dynamoDBMapper.load(CargoVisibilitySubscription.class, keyObj.getHashKey())))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));

        if (fullSubscriptions.isEmpty()) {
            log.info("Could not load any full Cargo Visibility Subscription objects for bill of lading: {}", billOfLadingNumber);
            return Optional.empty();
        }

        CargoVisibilitySubscription.sortByModifiedOnDesc(fullSubscriptions);
        return Optional.of(fullSubscriptions.get(0));
    }

    /**
     * Find subscription by either booking number or bill of lading number
     * Tries booking number first, then bill of lading if booking number is not provided
     *
     * @param bookingNumber      Booking number (optional)
     * @param billOfLadingNumber Bill of lading number (optional)
     * @param carrierScac        Carrier SCAC code
     * @return Latest subscription matching criteria
     */
    public Optional<CargoVisibilitySubscription> findLatestSubscription(String bookingNumber,
                                                                         String billOfLadingNumber,
                                                                         String carrierScac) {
        // Try booking number first if provided
        if (!Strings.isNullOrEmpty(bookingNumber)) {
            Optional<CargoVisibilitySubscription> result = findLatestSubscriptionByBookingNumber(bookingNumber, carrierScac);
            if (result.isPresent()) {
                return result;
            }
            log.debug("No subscription found by booking number {}, trying bill of lading", bookingNumber);
        }

        // Fall back to bill of lading if booking number not found or not provided
        if (!Strings.isNullOrEmpty(billOfLadingNumber)) {
            return findLatestSubscriptionByBillOfLading(billOfLadingNumber, carrierScac);
        }

        log.warn("Both bookingNumber and billOfLadingNumber are null/empty for carrierScac: {}", carrierScac);
        return Optional.empty();
    }


    List<CargoVisibilitySubscription> findByBookingNumberFromIndex(String bookingNumber, String carrierScac) {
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

    /**
     * Query subscriptions by bill of lading number from GSI
     *
     * @param billOfLadingNumber Bill of lading number
     * @param carrierScac        Carrier SCAC code
     * @return List of subscription key objects
     */
    List<CargoVisibilitySubscription> findByBillOfLadingFromIndex(String billOfLadingNumber, String carrierScac) {
        String trimmedBillOfLading = billOfLadingNumber == null ? null : billOfLadingNumber.trim();
        String trimmedCarrierScac = carrierScac == null ? null : carrierScac.trim();

        if (Strings.isNullOrEmpty(trimmedBillOfLading) || Strings.isNullOrEmpty(trimmedCarrierScac)) {
            log.warn("Cannot query GSI with null/empty key. billOfLadingNumber: {}, carrierScac: {}",
                    billOfLadingNumber, carrierScac);
            return Collections.emptyList();
        }

        return query(CargoVisibilitySubscription.BILL_OF_LADING_CARRIER_SCAC_INDEX, trimmedBillOfLading,
                trimmedCarrierScac, "billOfLadingNumber = :hashKeyValue AND carrierScac = :sortKeyValue");
    }
}
