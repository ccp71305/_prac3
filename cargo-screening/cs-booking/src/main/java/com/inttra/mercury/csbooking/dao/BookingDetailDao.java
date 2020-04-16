package com.inttra.mercury.csbooking.dao;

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
public class BookingDetailDao extends DynamoDBCrudRepository<BookingDetail, DynamoHashAndSortKey<String, String>> {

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

    public BookingDetail findBookingDetail(String bookingId, String sequenceNumber) {
        List<BookingDetail> bookingDetails =
                query(bookingId, sequenceNumber, "bookingId = :hashKeyValue and sequenceNumber = :sortKeyValue");
        if (bookingDetails != null && bookingDetails.size() > 0)
            return bookingDetails.get(0);
        return null;
    }
}
