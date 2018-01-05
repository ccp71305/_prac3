package com.inttra.mercury.booking.dao;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.booking.model.BookingDetail;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;

public class BookingDetailDao {

    private DynamoDBTableMapper<BookingDetail, String, Integer> tableMapper;

    @Inject
    public BookingDetailDao(DynamoDBMapper mapper) {
        tableMapper = mapper.newTableMapper(BookingDetail.class);
    }

    public List<BookingDetail> findByBookingId(String bookingId) {

        Map<String, AttributeValue> eav = new HashMap<String, AttributeValue>();
        eav.put(":bookingId", new AttributeValue().withS(bookingId));

        DynamoDBQueryExpression<BookingDetail> query = new DynamoDBQueryExpression<BookingDetail>()
                .withKeyConditionExpression("bookingId = :bookingId")
                .withExpressionAttributeValues(eav);

        return tableMapper.query(query);
    }

    public BookingDetail save(BookingDetail entity) {
        tableMapper.save(entity);
        return entity;
    }

}
