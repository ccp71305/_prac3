package com.inttra.mercury.booking.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBQueryExpression;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBScanExpression;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.inttra.mercury.booking.dynamodb.AbstractDynamoDBRepository;
import com.inttra.mercury.booking.model.Booking;

public class BookingDao extends AbstractDynamoDBRepository<Booking, String> {

  private DynamoDBMapper mapper;

  @Inject
  public BookingDao(DynamoDBMapper mapper) {
    super(mapper.newTableMapper(Booking.class));
    this.mapper = mapper;
  }

  public List<Booking> findByCarrierIdAndCarrierReferenceNumber(
      String carrierId, String carrierReferenceNumber) throws Exception {

    Booking booking = new Booking();
    booking.setCarrierId(carrierId);
    booking.setCarrierReferenceNumber(carrierReferenceNumber);

    DynamoDBQueryExpression<Booking> query =
        new DynamoDBQueryExpression<Booking>()
            .withIndexName(Booking.CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
            .withHashKeyValues(booking)
            .withConsistentRead(false);

    return query(query);
  }

  public List<Booking> findBySubmitterIdAndShipmentId(String submitterId, String shipmentId)
      throws Exception {

    Booking booking = new Booking();
    booking.setSubmitterId(submitterId);
    booking.setShipmentId(shipmentId);

    DynamoDBQueryExpression<Booking> query =
        new DynamoDBQueryExpression<Booking>()
            .withIndexName(Booking.SUBMITTER_ID_SHIPMENT_ID_INDEX)
            .withHashKeyValues(booking)
            .withConsistentRead(false);

    return query(query);
  }

  public List<Booking> findBySubmitterId(String submitterId) throws Exception {

    Map<String, AttributeValue> eav = new HashMap<String, AttributeValue>();
    eav.put(":submitterId", new AttributeValue().withS(submitterId));

    DynamoDBScanExpression scan =
        new DynamoDBScanExpression()
            .withFilterExpression("submitterId = :submitterId")
            .withExpressionAttributeValues(eav);

    return mapper.scan(Booking.class, scan);
  }

  public List<Booking> findByCarrierId(String carrierId) throws Exception {

    Map<String, AttributeValue> eav = new HashMap<String, AttributeValue>();
    eav.put(":carrierId", new AttributeValue().withS(carrierId));

    DynamoDBScanExpression scan =
        new DynamoDBScanExpression()
            .withFilterExpression("carrierId = :carrierId")
            .withExpressionAttributeValues(eav);

    return mapper.scan(Booking.class, scan);
  }
}
