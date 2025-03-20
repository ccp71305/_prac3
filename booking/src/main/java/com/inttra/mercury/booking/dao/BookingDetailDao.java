package com.inttra.mercury.booking.dao;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.inject.Inject;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.dynamo.respository.DYNAMO_READ_BEHAVIOUR;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BookingDetailDao extends DynamoDBCrudRepository<BookingDetail, DynamoHashAndSortKey<String, String>> {

    private static final String QUERY_EXPRESSION_GSI_INTTRA_REFERENCE_NUMBER = "inttraReferenceNumber = :hashKeyValue";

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
        if(bookingDetails != null && !bookingDetails.isEmpty())
            return bookingDetails.get(0);
        return null;
    }

    /**
     * Retrieves the latest booking detail for a given INTTRA reference number.
     *
     * @param inttraReferenceNumber The INTTRA reference number to search for.
     * @return The latest BookingDetail if found, otherwise null.
     */
    public BookingDetail getLatestBookingDetail(String inttraReferenceNumber) {
        List<BookingDetail> details = query(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX, inttraReferenceNumber,
                null, QUERY_EXPRESSION_GSI_INTTRA_REFERENCE_NUMBER, DYNAMO_READ_BEHAVIOUR.NOT_CONSISTENT);
        if(details != null && !details.isEmpty()) {
            BookingDetail latestBookingDetail = details.get(details.size() - 1);
            return findByBookingIdSequenceNumber(latestBookingDetail.getBookingId(), latestBookingDetail.getSequenceNumber());
        }
        return null;
    }
}
