package com.inttra.mercury.bkfeed.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.dynamo.respository.DynamoDBCrudRepository;
import com.inttra.mercury.dynamo.respository.DynamoRepositoryConfig;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;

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

    public String findBookingId(String inttraReferenceNumber) {
        List<BookingDetail> details = query(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX, inttraReferenceNumber,
                null, "inttraReferenceNumber = :hashKeyValue");
        if (details != null && details.size() > 0)
            return details.get(0).getBookingId();
        return null;
    }

    public BookingDetail findLatestVersion(String inttraReferenceNumber) {
        List<BookingDetail> details = query(BookingDetail.INTTRA_REFERENCE_NUMBER_INDEX, inttraReferenceNumber,
                null, "inttraReferenceNumber = :hashKeyValue");
        if (details != null && details.size() > 0)
            return findByBookingId(details.get(0).getBookingId()).get(details.size()-1);
        return null;
    }

    public List<BookingDetail> findByBookingId(String bookingId) {
        return query(bookingId, "bookingId = :hashKeyValue");
    }
}