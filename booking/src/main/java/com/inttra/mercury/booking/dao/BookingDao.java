package com.inttra.mercury.booking.dao;

import javax.inject.Inject;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.inttra.mercury.booking.dynamodb.AbstractDynamoDBRepository;
import com.inttra.mercury.booking.model.Booking;

public class BookingDao extends AbstractDynamoDBRepository<Booking, String>{

	
	@Inject
	public BookingDao(DynamoDBMapper ddm) {
		super(ddm.newTableMapper(Booking.class));
	}
	
    
}
