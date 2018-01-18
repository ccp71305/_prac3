package com.inttra.mercury.booking.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransactionInfo;

public interface Contract {

	@JsonIgnore
    public String getCarrierId();

	@JsonIgnore
    public String getShipperId();

	@JsonIgnore
    public String getForwarderId();

	@JsonIgnore
    public String getBookerId();

	@JsonIgnore
    public Party getCarrier();

	@JsonIgnore
    public String getBookingId();

	@JsonIgnore
    public void setBookingId(String bookingId);

	@JsonIgnore
    public BookingState getBookingStateValue();

	@JsonIgnore
    public String getCarrierReferenceNumber();

	@JsonIgnore
    public String getShipmentId();

	@JsonIgnore
    public Party getBooker();

    @JsonIgnore
    TransactionInfo getTransaction();
}
