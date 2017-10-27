package com.inttra.mercury.cam.bookingnotice.persistence;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.core.repository.AbstractDynamoDBRepository;

import javax.inject.Inject;

public class BookingNoticeWriter extends AbstractDynamoDBRepository<BookingNotice, String> {
    @Inject
    public BookingNoticeWriter(final DynamoDBMapper dynamoDBMapper) {
        super(dynamoDBMapper.newTableMapper(BookingNotice.class));
    }
}
