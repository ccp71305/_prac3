package com.inttra.mercury.booking.model;

import java.util.Date;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEpochDate;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.Auditable;
import com.inttra.mercury.booking.dynamodb.ContractTypeConverter;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.booking.dynamodb.Versioned;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = "BookingDetail")
@Data
@NoArgsConstructor
public class BookingDetail implements Versioned, Auditable, Expires {

	public static final String CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX =
			"carrierId_carrierReferenceNumber";

	public static final String BOOKER_ID_SHIPMENT_ID_INDEX = "bookerId_shipmentId";

	@DynamoDBHashKey
	private String bookingId;
	
	@DynamoDBRangeKey
	private String sequenceNumber;

	@DynamoDBVersionAttribute
	private Integer version;

	@DynamoDBAttribute
	private Audit audit;
	
	@DynamoDBAttribute
	@DynamoDBTypeConverted(converter = ContractTypeConverter.class)
	private Contract payload;

	@DynamoDBAttribute
	@DynamoDBTypeConvertedEpochDate
	private Date expiresOn;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = BOOKER_ID_SHIPMENT_ID_INDEX)
    private String bookerId;
    
    @DynamoDBIndexRangeKey(globalSecondaryIndexName = BOOKER_ID_SHIPMENT_ID_INDEX)
    private String shipmentId;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
    private String carrierId;
    
    @DynamoDBIndexRangeKey(globalSecondaryIndexName = CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
    private String carrierReferenceNumber;
    
    @DynamoDBAttribute
    @DynamoDBTypeConvertedEnum
    private BookingState state;
    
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

    @DynamoDBAttribute
    private String bookerName;
    
    @DynamoDBAttribute
    private String consigneeId;
    
    @DynamoDBAttribute
    private String consigneeName;
    
    @DynamoDBAttribute
    private String contractPartyId;
    
    @DynamoDBAttribute
    private String contractPartyName;
    
    @DynamoDBAttribute
    @DynamoDBTypeConvertedEnum
    private Channel channel;

	public BookingDetail(String bookingId, Contract payload, Date expiresOn) {
		this.bookingId = bookingId;
		this.payload = payload;
		this.sequenceNumber = String.format("m_%d_%s", System.currentTimeMillis(), payload.getBookingStateValue());
		this.expiresOn = expiresOn;
	}
	
}
