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

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class Input {
	
	// Header
	
	private String senderId;
	
	private String payloadId;
	
	@DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
	private OffsetDateTime timestamp;
	
	private String exportXlogId;
	
	private List<String> tracingTokens = new ArrayList<String>();
	
	// Properties
	
	@DynamoDBTypeConvertedEnum
	@NotNull
	private BookingAction action;
	
	private Integer sequenceNumber;
	
	@DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
	private OffsetDateTime messageDate;
	
	@DynamoDBTypeConverted(converter = OffsetDateTimeTypeConverter.class)
	private OffsetDateTime creationDate;
	
	private List<Contact> contacts = new ArrayList<Contact>();
	
	@DynamoDBTypeConvertedEnum
	private MoveType moveType;

	private String bookingId;
	
	private Integer bookingVersion;	
	
	private String carrierReferenceNumber;
	
	private String shipmentId;
		
	private List<Party> parties = new ArrayList<Party>();
	
	private List<Location> locations = new ArrayList<Location>();
	
	private Request request;
	
	public Input(BookingAction action) {
		this(null, action);
	}
	
	public Input(String bookingId, BookingAction action) {
		this.bookingId = bookingId;
		this.action = action;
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

	public void addTracingToken(String tracingToken) {
		tracingTokens.add(tracingToken);
	}
	
	public void addLocation(Location location) {
		locations.add(location);
	}

}
