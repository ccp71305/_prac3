package com.inttra.mercury.booking.model;

import java.util.Date;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEpochDate;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.Auditable;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.booking.dynamodb.Versioned;
import com.inttra.mercury.util.CollectionSupport;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = "Booking")
@Data
@NoArgsConstructor
public class Booking implements Versioned, Auditable, Expires {
	
	public static final String CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX = "carrierId_carrierReferenceNumber";
	
	public static final String SUBMITTER_ID_SHIPMENT_ID_INDEX = "submitterId_shipmentId";

	@NotNull
	@Min(1)
	@Max(35)
	@DynamoDBHashKey
	private String bookingId = UUID.randomUUID().toString().replaceAll("\\-", "");
	
	@DynamoDBVersionAttribute
	private Integer version;
	
	@DynamoDBAttribute
	private Audit audit;
	
	@DynamoDBAttribute
	private String parentBookingId;
	
	@DynamoDBIndexHashKey(globalSecondaryIndexName = CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
	private String carrierId;
	
	@DynamoDBAttribute
	private String carrierName;
	
	@DynamoDBAttribute
	private String shipperId;
	
	@DynamoDBAttribute
	private String shipperName;
	
	@DynamoDBAttribute
	private String forwarderId;
	
	@DynamoDBAttribute
	private String forwarderName;
	
	@DynamoDBIndexHashKey(globalSecondaryIndexName = SUBMITTER_ID_SHIPMENT_ID_INDEX)
	private String submitterId;
	
	@DynamoDBAttribute
	private String submitterName;
	
	@DynamoDBIndexRangeKey(globalSecondaryIndexName = SUBMITTER_ID_SHIPMENT_ID_INDEX)
	private String shipmentId;
	
	@DynamoDBIndexRangeKey(globalSecondaryIndexName = CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
	private String carrierReferenceNumber;
	
	@DynamoDBAttribute
	@DynamoDBTypeConvertedEnum
	private BookingState state;
	
	@DynamoDBAttribute
	@DynamoDBTypeConvertedEpochDate
	private Date expiresOn;

	public Set<Party> calcAllParties() {
		return CollectionSupport.list(new Party(PartyRole.SHIPPER, getShipperId(), getShipperName()), 
				new Party(PartyRole.FORWARDER, getForwarderId(), getForwarderName()), 
				new Party(PartyRole.SUBMITTER, getSubmitterId(), getSubmitterName()),
				new Party(PartyRole.CARRIER, getCarrierId(), getCarrierName())).stream().filter(x -> x.getPartyId() != null).collect(Collectors.toSet());
	}
	
	public Set<Party> calcCarrierCounterParties() {
		return calcAllParties().stream().filter(x -> x.getRole() != PartyRole.CARRIER).collect(Collectors.toSet());
	}
	
	public Party calcCarrier() {
		if (carrierId != null) {
			return new Party(PartyRole.CARRIER, getCarrierId(), getCarrierName());
		}
		else {
			return null;
		}
	}
	
}
