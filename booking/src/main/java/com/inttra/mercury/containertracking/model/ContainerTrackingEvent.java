package com.inttra.mercury.containertracking.model;

import java.util.Date;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.amazonaws.services.dynamodbv2.model.StreamViewType;
import com.inttra.mercury.booking.dynamodb.Audit;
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
public class ContainerTrackingEvent implements Expires, DynamoHashAndSortKey<String, String> {

	public static final String INTTRA_REFERENCE_NUMBER_AND_EQUIPMENT_ID_INDEX = "inttraReferenceNumber_equipmentId";
	
	@DynamoDBHashKey
    private String hashKey;
	
	@DynamoDBRangeKey
	private String sortKey;
	
	private String carrierId;
	
	private String carrierReferenceNumber;
	
    @DynamoDBIndexHashKey(globalSecondaryIndexName = INTTRA_REFERENCE_NUMBER_AND_EQUIPMENT_ID_INDEX)
	private String inttraReferenceNumber;

    @DynamoDBIndexRangeKey(globalSecondaryIndexName = INTTRA_REFERENCE_NUMBER_AND_EQUIPMENT_ID_INDEX)
	private String equipmentId;

    private String equipmentTypeId;

    private com.inttra.mercury.booking.model.Common.Artifacts.Date latestStatusDate;

    private String statusLocationCode;

    private String sealNumber;

    @DynamoDBVersionAttribute
    private Integer version;

    @DynamoDBAttribute
    private Audit audit;
    
    @DynamoDBAttribute
    @DynamoDBTypeConverted(converter = DateToEpochSecond.class)
    private Date expiresOn;

    @DynamoDBAttribute
    private ContainerTrackingEventMessage payload;
    
    public ContainerTrackingEvent(String carrierId, String inttraReferenceNumber, ContainerTrackingEventMessage payload, Date expiresOn) {
    	this.carrierId = carrierId;
    	this.inttraReferenceNumber = inttraReferenceNumber;
    	this.carrierReferenceNumber = payload.getCarrierReferenceNumber();
    	this.equipmentId = payload.getEquipmentId();
    	this.equipmentTypeId = payload.getEquipmentTypeId();
    	this.latestStatusDate = payload.getStatusDate();
    	this.statusLocationCode = payload.getStatusLocationCode();
    	this.sealNumber = payload.getSealNumber();
    	this.payload = payload;
    	setExpiresOn(expiresOn);
    	this.hashKey = calcHashKey(carrierId, carrierReferenceNumber);
    	this.sortKey = calcSortKey(payload.getZip(), payload.getTxSetHdrNumber());
    }
    
    public void setExpiresOn(Date expiresOn) {
        // drop millisec precision
        this.expiresOn = new Date((expiresOn.getTime() / 1000) * 1000);
    }
    
    public static final String calcHashKey(String carrierId, String carrierReferenceNumber) {
    	return String.format("%s_%s", carrierId, carrierReferenceNumber);
    }
    
    public static final String calcSortKey(String zip, long txSetHdrNumber) {
    	return String.format("ce_%s_%d", zip, txSetHdrNumber);
    }
}
