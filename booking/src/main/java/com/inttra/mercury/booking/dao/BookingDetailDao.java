package com.inttra.mercury.booking.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.dynamodb.AbstractDynamoDBRepository;

public class BookingDetailDao extends AbstractDynamoDBRepository<BookingDetail, String> {

	@Inject
	public BookingDetailDao(DynamoDBMapper ddm) {
		super(ddm.newTableMapper(BookingDetail.class));
	}
	
	public List<BookingDetail> findByBookingId(String bookingId) {
		
		Map<String, AttributeValue> eav = new HashMap<String, AttributeValue>();
		eav.put(":bookingId", new AttributeValue().withS(bookingId));
		
		DynamoDBQueryExpression<BookingDetail> q = new DynamoDBQueryExpression<BookingDetail>()
				.withKeyConditionExpression("bookingId = :bookingId")
				.withExpressionAttributeValues(eav);
		
		return tableMapper.query(q);
	}

}
