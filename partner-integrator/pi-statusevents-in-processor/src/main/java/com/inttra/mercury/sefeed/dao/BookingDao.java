package com.inttra.mercury.sefeed.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class BookingDao extends DynamoDBCrudRepository<BookingDetail, DynamoHashAndSortKey<String, String>> {

    @Inject
    public BookingDao(DynamoDBMapper dynamoDBMapper, DynamoDBMapperConfig dynamoDBMapperConfig) {
        super(dynamoDBMapper,
                dynamoDBMapperConfig,
                DynamoRepositoryConfig
                        .builder()
                        .domainType(BookingDetail.class)
                        .build()
        );
    }

    public List<BookingDetail> findByCarrierIdAndCarrierReferenceNumber(String carrierId,
                                                                        String carrierReferenceNumber) {
        List<BookingDetail> details = query(BookingDetail.CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX, carrierId,
                carrierReferenceNumber, "carrierId = :hashKeyValue and carrierReferenceNumber = :sortKeyValue");
        return findByBookingIds(details.stream().map(BookingDetail::getBookingId).collect(Collectors.toSet()));
    }

    public List<BookingDetail> findByCarrierScacAndCarrierReferenceNumber(String carrierScac, String carrierReferenceNumber) {
        List<BookingDetail> details = query(BookingDetail.CARRIER_SCAC_CARRIER_REFERENCE_NUMBER_INDEX, carrierScac,
                carrierReferenceNumber, "carrierScac = :hashKeyValue and carrierReferenceNumber = :sortKeyValue");
        return findByBookingIds(details.stream().map(BookingDetail::getBookingId).collect(Collectors.toSet()));
    }


    public List<BookingDetail> findByBookingIds(Set<String> bookingIds) {
        return bookingIds.stream()
                .flatMap(bookingId -> findByBookingId(bookingId).stream())
                .collect(Collectors.toList());
    }

    public List<BookingDetail> findByBookingId(String bookingId) {
        return query(bookingId, "bookingId = :hashKeyValue");
    }
}
