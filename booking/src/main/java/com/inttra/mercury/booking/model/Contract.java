package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

@DynamoDBDocument
public interface Contract {

    public String getCarrierId();

    public String getShipperId();

    public String getForwarderId();

    public String getBookerId();

    public Party getCarrier();

    public String getBookingId();

    public void setBookingId(String bookingId);

    public BookingState getBookingStateValue();

    public String getCarrierReferenceNumber();

    public String getShipmentId();

    public Party getBooker();
}
