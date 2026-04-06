package com.inttra.mercury.booking.dao;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.cloudsdk.database.api.DatabaseRepository;
import com.inttra.mercury.cloudsdk.database.api.id.DefaultCompositeKey;
import com.inttra.mercury.cloudsdk.database.impl.DefaultQuerySpec;
import com.inttra.mercury.cloudsdk.database.model.CloudAttributeValue;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Data Access Object for BookingDetail entity using cloud-sdk DynamoDB repository (AWS SDK 2.x).
 */
@Slf4j
public class BookingDetailDao {

    private final DatabaseRepository<BookingDetail, DefaultCompositeKey<String, String>> repository;

    /**
     * Compares two BookingDetail objects based on their sequence numbers.
     * Uses lexicographical comparison as per DynamoDB behavior.
     */
    private static final Comparator<BookingDetail> LEXICOGRAPHICAL_COMPARATOR = (bkDetail1, bkDetail2) -> {
        String sequenceNumber1 = Optional.ofNullable(bkDetail1).map(BookingDetail::getSequenceNumber).orElse(null);
        String sequenceNumber2 = Optional.ofNullable(bkDetail2).map(BookingDetail::getSequenceNumber).orElse(null);

        if (Strings.isNullOrEmpty(sequenceNumber1)) {
            return Strings.isNullOrEmpty(sequenceNumber2) ? 0 : -1;
        } else if (Strings.isNullOrEmpty(sequenceNumber2)) {
            return 1;
        }
        return sequenceNumber1.compareTo(sequenceNumber2);
    };

    @Inject
    public BookingDetailDao(DatabaseRepository<BookingDetail, DefaultCompositeKey<String, String>> repository) {
        if (repository == null) {
            throw new IllegalArgumentException("repository must not be null");
        }
        this.repository = repository;
    }

    /**
     * Saves a BookingDetail entity to DynamoDB.
     *
     * @param bookingDetail the BookingDetail to save
     * @return the saved BookingDetail
     */
    public BookingDetail save(BookingDetail bookingDetail) {
        if (bookingDetail == null) {
            throw new IllegalArgumentException("bookingDetail must not be null");
        }
        log.debug("Saving BookingDetail with bookingId: {}, sequenceNumber: {}", 
            bookingDetail.getBookingId(), bookingDetail.getSequenceNumber());
        return repository.save(bookingDetail);
    }

    /**
     * Finds all BookingDetail records by multiple booking IDs.
     *
     * @param bookingIds the set of booking IDs
     * @return list of BookingDetail records
     */
    public List<BookingDetail> findByBookingIds(Set<String> bookingIds) {
        if (bookingIds == null || bookingIds.isEmpty()) {
            return Collections.emptyList();
        }
        return bookingIds.stream()
            .flatMap(bookingId -> findByBookingId(bookingId).stream())
            .collect(Collectors.toList());
    }

    /**
     * Finds all BookingDetail records by booking ID (partition key query - returns all sequence numbers).
     *
     * @param bookingId the booking ID (partition key)
     * @return list of BookingDetail records with consistent read
     */
    public List<BookingDetail> findByBookingId(String bookingId) {
        if (Strings.isNullOrEmpty(bookingId)) {
            return Collections.emptyList();
        }
        
        log.debug("Finding BookingDetail by bookingId: {}", bookingId);
        
        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .partitionKeyName("bookingId")
            .partitionKeyValue(CloudAttributeValue.ofString(bookingId))
            .consistentRead(true)
            .build();
            
        return repository.query(querySpec);
    }

    /**
     * Finds BookingDetail records by INTTRA reference number using GSI.
     *
     * @param inttraReferenceNumber the INTTRA reference number
     * @return list of BookingDetail records (fetched with consistent read from main table)
     */
    public List<BookingDetail> findByInttraReferenceNumber(String inttraReferenceNumber) {
        if (Strings.isNullOrEmpty(inttraReferenceNumber)) {
            return Collections.emptyList();
        }
        
        log.debug("Finding BookingDetail by inttraReferenceNumber: {}", inttraReferenceNumber);
        
        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX)
            .partitionKeyName("inttraReferenceNumber")
            .partitionKeyValue(CloudAttributeValue.ofString(inttraReferenceNumber))
            .consistentRead(false)
            .build();
            
        List<BookingDetail> details = repository.query(querySpec);
        // Re-fetch with consistent read from main table
        return findByBookingIds(details.stream()
            .map(BookingDetail::getBookingId)
            .collect(Collectors.toSet()));
    }

    /**
     * Finds BookingDetail records by carrier ID and carrier reference number using GSI.
     *
     * @param carrierId the carrier ID
     * @param carrierReferenceNumber the carrier reference number
     * @return list of BookingDetail records (fetched with consistent read from main table)
     */
    public List<BookingDetail> findByCarrierIdAndCarrierReferenceNumber(String carrierId, String carrierReferenceNumber) {
        if (Strings.isNullOrEmpty(carrierId) || Strings.isNullOrEmpty(carrierReferenceNumber)) {
            return Collections.emptyList();
        }
        
        log.debug("Finding BookingDetail by carrierId: {}, carrierReferenceNumber: {}", carrierId, carrierReferenceNumber);
        
        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(BookingDetail.CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
            .partitionKeyName("carrierId")
            .partitionKeyValue(CloudAttributeValue.ofString(carrierId))
            .sortKeyName("carrierReferenceNumber")
            .sortKeyValue(CloudAttributeValue.ofString(carrierReferenceNumber))
            .sortKeyCondition("EQ")
            .consistentRead(false)
            .build();
            
        List<BookingDetail> details = repository.query(querySpec);
        // Re-fetch with consistent read from main table
        return findByBookingIds(details.stream()
            .map(BookingDetail::getBookingId)
            .collect(Collectors.toSet()));
    }

    /**
     * Finds BookingDetail records by booker ID and shipment ID using GSI.
     *
     * @param bookerId the booker ID
     * @param shipmentId the shipment ID
     * @return list of BookingDetail records (fetched with consistent read from main table)
     */
    public List<BookingDetail> findBySubmitterIdAndShipmentId(String bookerId, String shipmentId) {
        if (Strings.isNullOrEmpty(bookerId) || Strings.isNullOrEmpty(shipmentId)) {
            return Collections.emptyList();
        }
        
        log.debug("Finding BookingDetail by bookerId: {}, shipmentId: {}", bookerId, shipmentId);
        
        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(BookingDetail.BOOKER_ID_SHIPMENT_ID_INDEX)
            .partitionKeyName("bookerId")
            .partitionKeyValue(CloudAttributeValue.ofString(bookerId))
            .sortKeyName("shipmentId")
            .sortKeyValue(CloudAttributeValue.ofString(shipmentId))
            .sortKeyCondition("EQ")
            .consistentRead(false)
            .build();
            
        List<BookingDetail> details = repository.query(querySpec);
        // Re-fetch with consistent read from main table
        return findByBookingIds(details.stream()
            .map(BookingDetail::getBookingId)
            .collect(Collectors.toSet()));
    }

    /**
     * Finds BookingDetail records by carrier SCAC and carrier reference number using GSI.
     *
     * @param carrierScac the carrier SCAC
     * @param carrierReferenceNumber the carrier reference number
     * @return list of BookingDetail records (fetched with consistent read from main table)
     */
    public List<BookingDetail> findByCarrierScacAndCarrierReferenceNumber(String carrierScac, String carrierReferenceNumber) {
        if (Strings.isNullOrEmpty(carrierScac) || Strings.isNullOrEmpty(carrierReferenceNumber)) {
            return Collections.emptyList();
        }
        
        log.debug("Finding BookingDetail by carrierScac: {}, carrierReferenceNumber: {}", carrierScac, carrierReferenceNumber);
        
        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(BookingDetail.CARRIER_SCAC_CARRIER_REFERENCE_NUMBER_INDEX)
            .partitionKeyName("carrierScac")
            .partitionKeyValue(CloudAttributeValue.ofString(carrierScac))
            .sortKeyName("carrierReferenceNumber")
            .sortKeyValue(CloudAttributeValue.ofString(carrierReferenceNumber))
            .sortKeyCondition("EQ")
            .consistentRead(false)
            .build();
            
        List<BookingDetail> details = repository.query(querySpec);
        // Re-fetch with consistent read from main table
        return findByBookingIds(details.stream()
            .map(BookingDetail::getBookingId)
            .collect(Collectors.toSet()));
    }

    /**
     * Finds a specific BookingDetail by composite key (bookingId + sequenceNumber).
     *
     * @param bookingId the booking ID (partition key)
     * @param sequenceNumber the sequence number (sort key)
     * @return the BookingDetail if found, null otherwise
     */
    public BookingDetail findByBookingIdSequenceNumber(String bookingId, String sequenceNumber) {
        if (Strings.isNullOrEmpty(bookingId) || Strings.isNullOrEmpty(sequenceNumber)) {
            return null;
        }
        
        log.debug("Finding BookingDetail by bookingId: {}, sequenceNumber: {}", bookingId, sequenceNumber);
        
        DefaultCompositeKey<String, String> key = new DefaultCompositeKey<>(bookingId, sequenceNumber);
        return repository.findById(key, true).orElse(null);
    }

    /**
     * Retrieves the latest booking details for a given INTTRA reference number.
     * Returns the latest carrier and customer versions.
     *
     * @param inttraReferenceNumber the INTTRA reference number to search for
     * @return a list containing the latest booking details with and without carrier status
     */
    public List<BookingDetail> findLatestCarrierAndCustomerVersions(String inttraReferenceNumber) {
        if (Strings.isNullOrEmpty(inttraReferenceNumber)) {
            return Collections.emptyList();
        }
        
        DefaultQuerySpec querySpec = DefaultQuerySpec.builder()
            .indexName(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX)
            .partitionKeyName("inttraReferenceNumber")
            .partitionKeyValue(CloudAttributeValue.ofString(inttraReferenceNumber))
            .consistentRead(false)
            .build();
            
        List<BookingDetail> details = repository.query(querySpec);
        
        if (details != null && !details.isEmpty()) {
            // GSI results are not sorted - sort by sequence number
            Collections.sort(details, LEXICOGRAPHICAL_COMPARATOR);

            return Arrays.asList(
                    getLatestVersion(details, true),
                    getLatestVersion(details, false)
                ).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    /**
     * Retrieves the latest version of a BookingDetail from a list.
     */
    private BookingDetail getLatestVersion(List<BookingDetail> bookingDetails, boolean mustBeCarrierStatus) {
        if (bookingDetails == null || bookingDetails.isEmpty()) {
            return null;
        }
        return bookingDetails.stream()
            .filter(bookingDetail ->
                getStateFromSequenceNumber(bookingDetail.getSequenceNumber()).isCarrierStatus() == mustBeCarrierStatus
            )
            .reduce((firstBookingDetail, secondBookingDetail) -> secondBookingDetail)
            .map(latestBookingDetail -> 
                findByBookingIdSequenceNumber(latestBookingDetail.getBookingId(), latestBookingDetail.getSequenceNumber()))
            .orElse(null);
    }

    /**
     * Extracts the booking state from the sequence number.
     * Format: "m_epochTime_state_inttraReferenceNumber"
     */
    private BookingState getStateFromSequenceNumber(String sequenceNumber) {
        if (Strings.isNullOrEmpty(sequenceNumber)) {
            return null;
        }
        String[] splitArr = sequenceNumber.split("_");
        if (splitArr.length > 2) {
            return BookingState.fromValue(splitArr[2]);
        }
        return null;
    }

    /**
     * Deletes a BookingDetail by composite key.
     *
     * @param bookingId the booking ID
     * @param sequenceNumber the sequence number
     */
    public void delete(String bookingId, String sequenceNumber) {
        if (!Strings.isNullOrEmpty(bookingId) && !Strings.isNullOrEmpty(sequenceNumber)) {
            DefaultCompositeKey<String, String> key = new DefaultCompositeKey<>(bookingId, sequenceNumber);
            repository.deleteById(key);
        }
    }

    /**
     * Updates an existing BookingDetail.
     *
     * @param bookingDetail the BookingDetail to update
     * @return the updated BookingDetail
     */
    public BookingDetail update(BookingDetail bookingDetail) {
        if (bookingDetail == null) {
            throw new IllegalArgumentException("bookingDetail must not be null");
        }
        return repository.update(bookingDetail);
    }
}
