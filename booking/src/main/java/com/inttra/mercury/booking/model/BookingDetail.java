package com.inttra.mercury.booking.model;

import java.util.Date;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEpochDate;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.Auditable;
import com.inttra.mercury.booking.dynamodb.Expires;
import com.inttra.mercury.booking.dynamodb.Versioned;

import lombok.EqualsAndHashCode;

@DynamoDBTable(tableName = "BookingDetail")
@EqualsAndHashCode
public class BookingDetail implements Versioned, Auditable, Expires {
	
	private String bookingId;

	private Integer version;
	
	private Audit audit;
	
	private Integer sequenceNumber;
	
	private Input payload;
	
	private Date expiresOn;
	
	public BookingDetail() {
		super();
	}
	
	public BookingDetail(Integer version, Date expiresOn) {
		this.version = version;
		this.expiresOn = expiresOn;
	}

	@DynamoDBHashKey
	public String getBookingId() {
		return bookingId;
	}

	public void setBookingId(String bookingId) {
		this.bookingId = bookingId;
	}

	@DynamoDBRangeKey
	public Integer getSequenceNumber() {
		return sequenceNumber;
	}

	public void setSequenceNumber(Integer sequenceNumber) {
		this.sequenceNumber = sequenceNumber;
	}
	
	@Override
	@DynamoDBVersionAttribute
	public Integer getVersion() {
		return version;
	}

	@Override
	public void setVersion(Integer version) {
		this.version = version;
	}

	@Override
	@DynamoDBAttribute
	public Audit getAudit() {
		return audit;
	}

	@Override
	public void setAudit(Audit audit) {
		this.audit = audit;
	}
	
	@DynamoDBAttribute
	public Input getPayload() {
		return payload;
	}

	public void setPayload(Input payload) {
		this.payload = payload;
	}
	
	
	@DynamoDBAttribute
	@DynamoDBTypeConvertedEpochDate
	public Date getExpiresOn() {
		return expiresOn;
	}

	public void setExpiresOn(Date expiresOn) {
		this.expiresOn = expiresOn;
	}

}
