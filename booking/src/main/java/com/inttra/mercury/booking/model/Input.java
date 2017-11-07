package com.inttra.mercury.booking.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.validation.constraints.NotNull;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@DynamoDBDocument
@EqualsAndHashCode
@ToString
public class Input {
	
	@NotNull
	private BookingAction action;
	
	private String bookingId;
	
	private String carrierReferenceNumber;
	
	private String shipmentId;
	
	private String submitterId;
	
	private List<Party> parties = new ArrayList<Party>();
	
	public Input() {
		super();
	}
	
	public Input(BookingAction action) {
		this(null, action);
	}
	
	public Input(String bookingId, BookingAction action) {
		this.bookingId = bookingId;
		this.action = action;
	}

	public String getBookingId() {
		return bookingId;
	}
	
	public void setBookingId(String bookingId) {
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
	
	public String getShipmentId() {
		return shipmentId;
	}

	public void setShipmentId(String shipmentId) {
		this.shipmentId = shipmentId;
	}
	
	public String getSubmitterId() {
		return submitterId;
	}

	public void setSubmitterId(String submitterInttraId) {
		this.submitterId = submitterInttraId;
	}

	public List<Party> getParties() {
		return parties;
	}

	public void setParties(List<Party> parties) {
		this.parties = parties;
	}
	
	@DynamoDBIgnore
	public Optional<Party> getSinglePartyOfType(PartyRole pr) {
		return parties.stream().filter(x -> x.getRole() == pr).findFirst();
	}
	
	@DynamoDBIgnore
	@JsonIgnore
	public String getCarrierId() {
		return getSinglePartyOfType(PartyRole.CARRIER).map(x -> x.getPartyId()).orElse(null);
	}

	public String getCarrierReferenceNumber() {
		return carrierReferenceNumber;
	}

	public void setCarrierReferenceNumber(String carrierReferenceNumber) {
		this.carrierReferenceNumber = carrierReferenceNumber;
	}

	@DynamoDBIgnore
	public String getShipperId() {
		return getSinglePartyOfType(PartyRole.SHIPPER).map(x -> x.getPartyId()).orElse(null);
	}

	@DynamoDBIgnore
	public String getForwarderId() {
		return getSinglePartyOfType(PartyRole.FORWARDER).map(x -> x.getPartyId()).orElse(null);
	}
	
	public void addParty(Party party) {
		parties.add(party);
	}

}
