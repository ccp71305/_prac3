package com.inttra.mercury.booking.model;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.validation.constraints.NotNull;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.dynamodb.OffsetDateTimeTypeConverter;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@DynamoDBDocument
@EqualsAndHashCode
@ToString
public class Input {
	
	// Header
	
	private String senderId;
	
	private String payloadId;
	
	private OffsetDateTime timestamp;
	
	private String exportXlogId;
	
	private List<String> tracingTokens = new ArrayList<String>();
	
	// Properties
	
	private BookingAction action;
	
	private Integer sequenceNumber;
	
	private OffsetDateTime messageDate;
	
	private OffsetDateTime creationDate;
	
	private List<Contact> contacts = new ArrayList<Contact>();
	
	private MoveType moveType;

	private String bookingId;
	
	private Integer bookingVersion;	
	
	private String carrierReferenceNumber;
	
	private String shipmentId;
		
	private List<Party> parties = new ArrayList<Party>();
	
	private List<Location> locations = new ArrayList<Location>();
	
	private Request request;
	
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
	
	@DynamoDBIgnore
	public String getSubmitterId() {
		return getSinglePartyOfType(PartyRole.SUBMITTER).map(x -> x.getPartyId()).orElse(null);
	}
	
	public void addParty(Party party) {
		parties.add(party);
	}

	public String getSenderId() {
		return senderId;
	}

	public void setSenderId(String senderId) {
		this.senderId = senderId;
	}

	public String getPayloadId() {
		return payloadId;
	}

	public void setPayloadId(String payloadId) {
		this.payloadId = payloadId;
	}

	@DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
	public OffsetDateTime getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(OffsetDateTime timestamp) {
		this.timestamp = timestamp;
	}

	public String getExportXlogId() {
		return exportXlogId;
	}

	public void setExportXlogId(String exportXlogId) {
		this.exportXlogId = exportXlogId;
	}

	public List<String> getTracingTokens() {
		return tracingTokens;
	}

	public void setTracingTokens(List<String> trackingTokens) {
		this.tracingTokens = trackingTokens;
	}

	public Integer getSequenceNumber() {
		return sequenceNumber;
	}

	public void setSequenceNumber(Integer sequenceNumber) {
		this.sequenceNumber = sequenceNumber;
	}

	@DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
	public OffsetDateTime getMessageDate() {
		return messageDate;
	}

	public void setMessageDate(OffsetDateTime messageDate) {
		this.messageDate = messageDate;
	}

	@DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
	public OffsetDateTime getCreationDate() {
		return creationDate;
	}

	public void setCreationDate(OffsetDateTime creationDate) {
		this.creationDate = creationDate;
	}

	public List<Contact> getContacts() {
		return contacts;
	}

	public void setContacts(List<Contact> contacts) {
		this.contacts = contacts;
	}

	@DynamoDBTypeConvertedEnum
	public MoveType getMoveType() {
		return moveType;
	}

	public void setMoveType(MoveType moveType) {
		this.moveType = moveType;
	}

	public Integer getBookingVersion() {
		return bookingVersion;
	}

	public void setBookingVersion(Integer bookingVersion) {
		this.bookingVersion = bookingVersion;
	}

	public List<Location> getLocations() {
		return locations;
	}

	public void setLocations(List<Location> locations) {
		this.locations = locations;
	}

	public Request getRequest() {
		return request;
	}

	public void setRequest(Request request) {
		this.request = request;
	}

}
