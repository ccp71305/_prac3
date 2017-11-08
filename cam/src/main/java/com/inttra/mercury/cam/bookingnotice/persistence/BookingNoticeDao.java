package com.inttra.mercury.cam.bookingnotice.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTableMapper;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BookingNoticeDao extends AbstractDynamoDBRepository<BookingNotice, String> {
    @Inject
    public BookingNoticeDao(final DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(BookingNotice.class));
    }

    public BookingNoticeDao(DynamoDBTableMapper<BookingNotice, String, ?> mapper) {
        super(mapper);
    }

    public List<BookingNotice> getBookingNotices(String freightForwarderReference) {
        final Map<String, AttributeValue> eav = new HashMap<>();
        eav.put(":freightForwarderReference", new AttributeValue().withS(freightForwarderReference));

        final DynamoDBQueryExpression<BookingNotice> queryExpression = new DynamoDBQueryExpression<BookingNotice>()
                .withIndexName("globalFreightForwarderReference-index")
                .withConsistentRead(false)
                .withKeyConditionExpression("freightForwarderReference = :freightForwarderReference")
                .withExpressionAttributeValues(eav);

        return query(queryExpression);
    }
}
