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
        if (details != null && details.size() >= 1) {
            String inttraRefNumber = findByBookingId(details.get(0).getBookingId()).get(0).getInttraReferenceNumber();
            details = findByInttraReferenceNumber(inttraRefNumber);
        }
        return details;
    }

    public List<BookingDetail> findByInttraReferenceNumber(String inttraReferenceNumber) {
        List<BookingDetail> details = query(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX, inttraReferenceNumber,
                null, "inttraReferenceNumber = :hashKeyValue");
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
