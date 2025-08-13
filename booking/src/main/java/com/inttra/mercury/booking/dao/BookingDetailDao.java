package com.inttra.mercury.booking.dao;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.BookingState;
import jakarta.inject.Inject;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BookingDetailDao extends DynamoDBCrudRepository<BookingDetail, DynamoHashAndSortKey<String, String>> {

    private static final String QUERY_EXPRESSION_GSI_INTTRA_REFERENCE_NUMBER = "inttraReferenceNumber = :hashKeyValue";

    /**
     * Compares two BookingDetail objects based on their sequence numbers.
     *
     * This method compares the sequence numbers of two BookingDetail objects.
     * If both sequence numbers are null or empty, it returns 0.
     * If only the first sequence number is null or empty, it returns -1.
     * If only the second sequence number is null or empty, it returns 1.
     * Otherwise, it compares the two sequence numbers lexicographically.
     *
     * @param bkDetail1 the first BookingDetail object to compare
     * @param bkDetail2 the second BookingDetail object to compare
     * @return a negative integer, zero, or a positive integer as the first argument
     *         is less than, equal to, or greater than the second
     */
    private static final Comparator<BookingDetail> LEXICOGRAPHICAL_COMPARATOR = new Comparator<BookingDetail>() {
        @Override
        public int compare(BookingDetail bkDetail1, BookingDetail bkDetail2) {
            String sequenceNumber1 = Optional.ofNullable(bkDetail1).map(BookingDetail::getSequenceNumber).orElse(null);
            String sequenceNumber2 = Optional.ofNullable(bkDetail2).map(BookingDetail::getSequenceNumber).orElse(null);

            if (Strings.isNullOrEmpty(sequenceNumber1)) {
                return Strings.isNullOrEmpty(sequenceNumber2) ? 0 : -1;
            } else if (Strings.isNullOrEmpty(sequenceNumber2)) {
                return 1;
            }
            return sequenceNumber1.compareTo(sequenceNumber2);
        }
    };

    @Inject
    public BookingDetailDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
            dynamoDBMapperConfig,
            DynamoRepositoryConfig
                .builder()
                .domainType(BookingDetail.class)
                .build()
        );
    }

    public List<BookingDetail> findByBookingIds(Set<String> bookingIds) {
        return bookingIds.stream()
            .flatMap(bookingId -> findByBookingId(bookingId).stream())
            .collect(Collectors.toList());
    }

    public List<BookingDetail> findByBookingId(String bookingId) {
        return query(bookingId, "bookingId = :hashKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
    }

    public List<BookingDetail> findByInttraReferenceNumber(String inttraReferenceNumber) {
        List<BookingDetail> details = query(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX, inttraReferenceNumber,
                null, QUERY_EXPRESSION_GSI_INTTRA_REFERENCE_NUMBER, DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        return findByBookingIds(details.stream().map(BookingDetail::getBookingId).collect(Collectors.toSet()));
    }

    public List<BookingDetail> findByCarrierIdAndCarrierReferenceNumber(String carrierId,
                                                                        String carrierReferenceNumber) {

        List<BookingDetail> details = query(BookingDetail.CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX, carrierId,
            carrierReferenceNumber, "carrierId = :hashKeyValue and carrierReferenceNumber = :sortKeyValue", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        return findByBookingIds(details.stream().map(BookingDetail::getBookingId).collect(Collectors.toSet()));
    }

    public List<BookingDetail> findBySubmitterIdAndShipmentId(String bookerId, String shipmentId) {

        List<BookingDetail> details = query(BookingDetail.BOOKER_ID_SHIPMENT_ID_INDEX, bookerId,
            shipmentId, "bookerId = :hashKeyValue and shipmentId = :sortKeyValue", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        return findByBookingIds(details.stream().map(BookingDetail::getBookingId).collect(Collectors.toSet()));
    }

    public List<BookingDetail> findByCarrierScacAndCarrierReferenceNumber(String carrierScac, String carrierReferenceNumber) {
    	List<BookingDetail> details = query(BookingDetail.CARRIER_SCAC_CARRIER_REFERENCE_NUMBER_INDEX, carrierScac,
    			carrierReferenceNumber, "carrierScac = :hashKeyValue and carrierReferenceNumber = :sortKeyValue", DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        return findByBookingIds(details.stream().map(BookingDetail::getBookingId).collect(Collectors.toSet()));
    }
    
    public BookingDetail findByBookingIdSequenceNumber(String bookingId, String sequenceNumber){
        List<BookingDetail> bookingDetails = query(bookingId, sequenceNumber,
            "bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue", DYNAMO_READ_BEHAVIOUR.CONSISTENT);
        if(bookingDetails != null && !bookingDetails.isEmpty()){
            return bookingDetails.get(0);
            }
        return null;
    }

    /**
     * Retrieves the latest booking details for a given INTTRA reference number.
     *
     * This method queries the database for booking details associated with the provided
     * INTTRA reference number. Then it return the Latest Carrier and Customer Versions
     *
     * @param inttraReferenceNumber the INTTRA reference number to search for
     * @return a list containing the latest booking details with and without carrier status,
     *         or null if no booking details are found
     */
    public List<BookingDetail> findLatestCarrierAndCustomerVersions(String inttraReferenceNumber) {
        List<BookingDetail> details = query(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX, inttraReferenceNumber,
                null, QUERY_EXPRESSION_GSI_INTTRA_REFERENCE_NUMBER, DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        if(details != null && !details.isEmpty()) {
            // BookingDetails obtained from GSI are not sorted, this is because
            // When a Global Secondary Index (GSI) in DynamoDB is created with only a partition key (hash key) and no sort key,
            // you won't have the built-in ability to sort the results directly within DynamoDB.
            // This is because sorting in DynamoDB relies on the sort key attribute.
            // So, we need to add additional sort to the BookingDetails based on sequence number.
            // Dynamo DB uses LEXICOGRAPHICAL_COMPARATOR (https://aws.amazon.com/blogs/database/effective-data-sorting-with-amazon-dynamodb/)
            Collections.sort(details, LEXICOGRAPHICAL_COMPARATOR);

            return Arrays.asList(getLatestVersion(details, true), getLatestVersion(details, false))
                    .stream().filter(Objects::nonNull).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }


  /**
   * Retrieves the latest version of a BookingDetail from a list of booking details.
   *
   * @param bookingDetails the list of BookingDetail objects to search through
   * @param mustBeCarrierStatus a boolean indicating whether the BookingDetail must have a carrier status
   * @return the latest BookingDetail that matches the criteria, or null if none found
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
              .map(latestBookingDetail -> findByBookingIdSequenceNumber(latestBookingDetail.getBookingId(), latestBookingDetail.getSequenceNumber()))
              .orElse(null);
  }

    /**
     * Extracts the booking state from the given sequence number.
     *
     * The sequence number is expected to be in the format "m_epochTime_state_inttraReferenceNumber".
     * This method splits the sequence number by underscores and returns the third element as a BookingState.
     * If the sequence number is null, empty, or does not contain a state, it returns null.
     *
     * @param sequenceNumber the sequence number to extract the booking state from
     * @return the BookingState extracted from the sequence number, or null if the sequence number is invalid
     */
   private BookingState getStateFromSequenceNumber(@NotEmpty String sequenceNumber) {
        String[] splitArr = sequenceNumber.split("_");
        return BookingState.fromValue(splitArr[2]);
    }
}
