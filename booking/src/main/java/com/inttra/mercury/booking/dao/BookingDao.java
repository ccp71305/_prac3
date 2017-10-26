package com.inttra.mercury.booking.dao;

import java.util.List;

import javax.inject.Inject;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.inttra.mercury.booking.dynamodb.AbstractDynamoDBRepository;
import com.inttra.mercury.booking.model.Booking;

public class BookingDao extends AbstractDynamoDBRepository<Booking, String> {

	@Inject
	public BookingDao(DynamoDBMapper ddm) {
		super(ddm.newTableMapper(Booking.class));
	}
	
	public List<Booking> findByCarrierIdAndCarrierReferenceNumber(String carrierId, String carrierReferenceNumber) throws Exception {
		
		Booking b = new Booking();
		b.setCarrierId(carrierId);
		b.setCarrierReferenceNumber(carrierReferenceNumber);
		
		DynamoDBQueryExpression<Booking> q = new DynamoDBQueryExpression<Booking>()
				.withIndexName(Booking.CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
				.withHashKeyValues(b)
				.withConsistentRead(false);
		
		return query(q);
	}
	
	public List<Booking> findBySubmitterIdAndShipmentId(String submitterId, String shipmentId) throws Exception {
		
		Booking b = new Booking();
		b.setSubmitterId(submitterId);
		b.setShipmentId(shipmentId);
		
		DynamoDBQueryExpression<Booking> q = new DynamoDBQueryExpression<Booking>()
				.withIndexName(Booking.SUBMITTER_ID_SHIPMENT_ID_INDEX)
				.withHashKeyValues(b)
				.withConsistentRead(false);
		
		return query(q);

	}
    
}
