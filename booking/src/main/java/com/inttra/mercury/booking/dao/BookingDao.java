package com.inttra.mercury.booking.dao;

import javax.inject.Inject;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.dynamodb.AbstractDynamoDBRepository;

public class BookingDao extends AbstractDynamoDBRepository<Booking, String> {

	@Inject
	public BookingDao(DynamoDBMapper ddm) {
		super(ddm.newTableMapper(Booking.class));
	}

}
