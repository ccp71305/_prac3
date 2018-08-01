package com.inttra.mercury.containertracking.model;

import java.util.Date;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.amazonaws.services.dynamodbv2.model.StreamViewType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.booking.model.DateToEpochSecond;
import com.inttra.mercury.dynamo.annotation.DynamoDBStream;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;

import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBTable(tableName = "ContainerTrackingEvent")
@Data
@NoArgsConstructor
@DynamoDBStream(StreamViewType.NEW_IMAGE)
@JsonIgnoreProperties(ignoreUnknown=true)
public class ContainerTrackingEvent implements Expires, DynamoHashAndSortKey<String, String> {

	@DynamoDBHashKey
    private String hashKey;
	
	@DynamoDBRangeKey
	private String sortKey;
	
	private String carrierScac;
	
	private String carrierReferenceNumber;
	
    @DynamoDBVersionAttribute
    private Integer version;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = ContainerTrackingEventMessageConverter.class)
    private ContainerTrackingEventMessage payload;
    
    public ContainerTrackingEvent(ContainerTrackingEventMessage payload, Date expiresOn) {
    	this.carrierScac = payload.getCarrierScac();
    	this.carrierReferenceNumber = payload.getCarrierReferenceNumber();
    	this.payload = payload;
    	setExpiresOn(expiresOn);
    	this.hashKey = calcHashKey(carrierScac, carrierReferenceNumber);
    	this.sortKey = calcSortKey(payload.getZip(), payload.getTxSetHdrNumber());
    }
    
    public void setExpiresOn(Date expiresOn) {
        // drop millisec precision
        this.expiresOn = new Date((expiresOn.getTime() / 1000) * 1000);
    }
    
    public static final String calcHashKey(String carrierScac, String carrierReferenceNumber) {
    	return String.format("%s_%s", carrierScac, carrierReferenceNumber);
    }
    
    public static final String calcSortKey(String zip, long txSetHdrNumber) {
    	return String.format("ce_%s_%d", zip, txSetHdrNumber);
    }
}
