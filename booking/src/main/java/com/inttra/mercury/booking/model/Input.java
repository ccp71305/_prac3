package com.inttra.mercury.booking.model;

import java.util.Optional;

import javax.validation.constraints.NotNull;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.dao.OptionalStringTypeConverter;

@DynamoDBDocument
public class Input {
	
	private BookingAction action;
	
	private Optional<String> bookingId = Optional.empty();
	
	private Optional<String> carrierReferenceNumber = Optional.empty();
	
	private Optional<String> shipmentId = Optional.empty();
	
	private Optional<String> submitterId = Optional.empty();
	
	private Optional<String> submitterAlias = Optional.empty();
	
	private Optional<String> carrierId = Optional.empty();
	
	private Optional<String> carrierScac = Optional.empty();
	
	private Optional<String> shipperId = Optional.empty();
	
	private Optional<String> forwarderId = Optional.empty();
	
	public Input() {
		super();
	}
	
	public Input(BookingAction action) {
		this(null, action);
	}
	
	public Input(String bookingId, BookingAction action) {
		this.bookingId = Optional.ofNullable(bookingId);
		this.action = action;
	}

	@DynamoDBTypeConverted(converter = OptionalStringTypeConverter.class)
	public Optional<String> getBookingId() {
		return bookingId;
	}
	
	public void setBookingId(Optional<String> bookingId) {
		this.bookingId = bookingId;
	}
	
	@DynamoDBTypeConvertedEnum
	@NotNull
	public BookingAction getAction() {
		return action;
	}
	
	public void setAction(BookingAction action) {
		this.action = action;
	}
	
	@DynamoDBTypeConverted(converter = OptionalStringTypeConverter.class)
	public Optional<String> getShipmentId() {
		return shipmentId;
	}

	public void setShipmentId(Optional<String> shipmentId) {
		this.shipmentId = shipmentId;
	}
	
	@DynamoDBTypeConverted(converter = OptionalStringTypeConverter.class)
	public Optional<String> getSubmitterId() {
		return submitterId;
	}

	public void setSubmitterId(Optional<String> submitterInttraId) {
		this.submitterId = submitterInttraId;
	}

	@DynamoDBTypeConverted(converter = OptionalStringTypeConverter.class)
	public Optional<String> getSubmitterAlias() {
		return submitterAlias;
	}

	public void setSubmitterAlias(Optional<String> submitterPartnerAlias) {
		this.submitterAlias = submitterPartnerAlias;
	}

	@DynamoDBTypeConverted(converter = OptionalStringTypeConverter.class)
	public Optional<String> getCarrierId() {
		return carrierId;
	}

	public void setCarrierId(Optional<String> carrierInttraId) {
		this.carrierId = carrierInttraId;
	}

	@DynamoDBTypeConverted(converter = OptionalStringTypeConverter.class)
	public Optional<String> getCarrierScac() {
		return carrierScac;
	}

	public void setCarrierScac(Optional<String> carrierScac) {
		this.carrierScac = carrierScac;
	}

	@DynamoDBTypeConverted(converter = OptionalStringTypeConverter.class)
	public Optional<String> getCarrierReferenceNumber() {
		return carrierReferenceNumber;
	}

	public void setCarrierReferenceNumber(Optional<String> carrierReferenceNumber) {
		this.carrierReferenceNumber = carrierReferenceNumber;
	}

	@DynamoDBTypeConverted(converter = OptionalStringTypeConverter.class)
	public Optional<String> getShipperId() {
		return shipperId;
	}

	public void setShipperId(Optional<String> shipperId) {
		this.shipperId = shipperId;
	}

	@DynamoDBTypeConverted(converter = OptionalStringTypeConverter.class)
	public Optional<String> getForwarderId() {
		return forwarderId;
	}

	public void setForwarderId(Optional<String> forwarderId) {
		this.forwarderId = forwarderId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((action == null) ? 0 : action.hashCode());
		result = prime * result + ((carrierId == null) ? 0 : carrierId.hashCode());
		result = prime * result + ((carrierScac == null) ? 0 : carrierScac.hashCode());
		result = prime * result
				+ ((bookingId == null) ? 0 : bookingId.hashCode());
		result = prime * result + ((carrierReferenceNumber == null) ? 0 : carrierReferenceNumber.hashCode());
		result = prime * result + ((shipmentId == null) ? 0 : shipmentId.hashCode());
		result = prime * result + ((submitterId == null) ? 0 : submitterId.hashCode());
		result = prime * result + ((submitterAlias == null) ? 0 : submitterAlias.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Input other = (Input) obj;
		if (action != other.action)
			return false;
		if (carrierId == null) {
			if (other.carrierId != null)
				return false;
		} else if (!carrierId.equals(other.carrierId))
			return false;
		if (carrierScac == null) {
			if (other.carrierScac != null)
				return false;
		} else if (!carrierScac.equals(other.carrierScac))
			return false;
		if (bookingId == null) {
			if (other.bookingId != null)
				return false;
		} else if (!bookingId.equals(other.bookingId))
			return false;
		if (carrierReferenceNumber == null) {
			if (other.carrierReferenceNumber != null)
				return false;
		} else if (!carrierReferenceNumber.equals(other.carrierReferenceNumber))
			return false;
		if (shipmentId == null) {
			if (other.shipmentId != null)
				return false;
		} else if (!shipmentId.equals(other.shipmentId))
			return false;
		if (submitterId == null) {
			if (other.submitterId != null)
				return false;
		} else if (!submitterId.equals(other.submitterId))
			return false;
		if (submitterAlias == null) {
			if (other.submitterAlias != null)
				return false;
		} else if (!submitterAlias.equals(other.submitterAlias))
			return false;
		return true;
	}
	
}
