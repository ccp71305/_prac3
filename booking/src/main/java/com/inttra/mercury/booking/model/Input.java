package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.validation.constraints.NotNull;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.dao.OptionalStringTypeConverter;

@DynamoDBDocument
public class Input {
	
	@NotNull
	private BookingAction action;
	
	private Optional<String> bookingId = Optional.empty();
	
	private Optional<String> carrierReferenceNumber = Optional.empty();
	
	private Optional<String> shipmentId = Optional.empty();
	
	private Optional<String> submitterId = Optional.empty();
	
	private List<Party> parties = new ArrayList<Party>();
	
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

	@DynamoDBAttribute
	public List<Party> getParties() {
		return parties;
	}

	public void setParties(List<Party> parties) {
		this.parties = parties;
	}
	
	public void addParties(Party party) {
		parties.add(party);
	}

	@JsonIgnore
	public Optional<Party> getSinglePartyOfType(PartyRole pr) {
		return parties.stream().filter(x -> x.getRole() == pr).findFirst();
	}
	
	@DynamoDBTypeConverted(converter = OptionalStringTypeConverter.class)
	public Optional<String> getCarrierId() {
		return getSinglePartyOfType(PartyRole.CARRIER).map(x -> x.getPartyId());
	}

	public void setCarrierId(Optional<String> carrierId) {
		carrierId.ifPresent(x -> parties.add(new Party(PartyRole.CARRIER, x)));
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
		return getSinglePartyOfType(PartyRole.SHIPPER).map(x -> x.getPartyId());
	}

	public void setShipperId(Optional<String> shipperId) {
		shipperId.ifPresent(x -> parties.add(new Party(PartyRole.CARRIER, x)));
	}

	@DynamoDBTypeConverted(converter = OptionalStringTypeConverter.class)
	public Optional<String> getForwarderId() {
		return getSinglePartyOfType(PartyRole.FORWARDER).map(x -> x.getPartyId());
	}

	public void setForwarderId(Optional<String> forwarderId) {
		forwarderId.ifPresent(x -> parties.add(new Party(PartyRole.CARRIER, x)));
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((action == null) ? 0 : action.hashCode());
		result = prime * result + ((bookingId == null) ? 0 : bookingId.hashCode());
		result = prime * result + ((carrierReferenceNumber == null) ? 0 : carrierReferenceNumber.hashCode());
		result = prime * result + ((parties == null) ? 0 : parties.hashCode());
		result = prime * result + ((shipmentId == null) ? 0 : shipmentId.hashCode());
		result = prime * result + ((submitterId == null) ? 0 : submitterId.hashCode());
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
		if (parties == null) {
			if (other.parties != null)
				return false;
		} else if (!parties.equals(other.parties))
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
		return true;
	}
	
}
