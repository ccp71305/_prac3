package com.inttra.mercury.booking.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.inject.Inject;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.booking.dynamodb.AbstractDynamoDBRepository;
import com.inttra.mercury.booking.model.Booking;

public class BookingDao extends AbstractDynamoDBRepository<Booking, String> {

	private DynamoDBMapper ddm;
	
	@Inject
	public BookingDao(DynamoDBMapper ddm) {
		super(ddm.newTableMapper(Booking.class));
		this.ddm = ddm;
	}
	
	public List<Booking> findByCarrierIdAndCarrierReferenceNumber(String carrierId, String carrierReferenceNumber) throws Exception {
		
		Booking b = new Booking();
		b.setCarrierId(carrierId);
		b.setCarrierReferenceNumber(Optional.of(carrierReferenceNumber));
		
		DynamoDBQueryExpression<Booking> q = new DynamoDBQueryExpression<Booking>()
				.withIndexName(Booking.CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
				.withHashKeyValues(b)
				.withConsistentRead(false);
		
		return query(q);
	}
	
	public List<Booking> findBySubmitterIdAndShipmentId(String submitterId, String shipmentId) throws Exception {
		
		Booking b = new Booking();
		b.setSubmitterId(Optional.of(submitterId));
		b.setShipmentId(Optional.of(shipmentId));
		
		DynamoDBQueryExpression<Booking> q = new DynamoDBQueryExpression<Booking>()
				.withIndexName(Booking.SUBMITTER_ID_SHIPMENT_ID_INDEX)
				.withHashKeyValues(b)
				.withConsistentRead(false);
		
		return query(q);

	}
	
	public List<Booking> findBySubmitterId(String submitterId) throws Exception {

		Map<String, AttributeValue> eav = new HashMap<String, AttributeValue>();
		eav.put(":submitterId", new AttributeValue().withS(submitterId));
		
		DynamoDBScanExpression s = new DynamoDBScanExpression()
				.withFilterExpression("submitterId = :submitterId")
				.withExpressionAttributeValues(eav);
		
		return ddm.scan(Booking.class, s);

	}
	
	public List<Booking> findByCarrierId(String carrierId) throws Exception {

		Map<String, AttributeValue> eav = new HashMap<String, AttributeValue>();
		eav.put(":carrierId", new AttributeValue().withS(carrierId));
		
		DynamoDBScanExpression s = new DynamoDBScanExpression()
				.withFilterExpression("carrierId = :carrierId")
				.withExpressionAttributeValues(eav);
		
		return ddm.scan(Booking.class, s);
	}
    
}
