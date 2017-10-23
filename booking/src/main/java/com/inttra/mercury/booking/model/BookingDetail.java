package com.inttra.mercury.booking.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.Auditable;
import com.inttra.mercury.booking.dynamodb.Versioned;

@DynamoDBTable(tableName = "BookingDetail")
public class BookingDetail implements Versioned, Auditable {
	
	private String bookingId;

	private Integer sequenceNumber;
	
	private Audit audit;
	
	private Integer version;
	
	private Input payload;
	
	private String carrierId;
	
	private String shipperId;
	
	private String forwarderId;
	
	public BookingDetail() {
		super();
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
	
	@DynamoDBIndexRangeKey(globalSecondaryIndexNames = { "carrierId", "shipperId", "forwarderId" })
	public String getBookingIdSequenceNumber() {
		return String.format("%s:%s", getBookingId(), getSequenceNumber());
	}
	
	public void setBookingIdSequenceNumber(String bookingIdSequenceNumber) {
		// derived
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

	@DynamoDBIndexHashKey(globalSecondaryIndexName = "carrierId")
	public String getCarrierId() {
		return carrierId;
	}

	public void setCarrierId(String carrierId) {
		this.carrierId = carrierId;
	}

	@DynamoDBIndexHashKey(globalSecondaryIndexName = "shipperId")
	public String getShipperId() {
		return shipperId;
	}

	public void setShipperId(String shipperId) {
		this.shipperId = shipperId;
	}

	@DynamoDBIndexHashKey(globalSecondaryIndexName = "forwarderId")
	public String getForwarderId() {
		return forwarderId;
	}

	public void setForwarderId(String forwarderId) {
		this.forwarderId = forwarderId;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((audit == null) ? 0 : audit.hashCode());
		result = prime * result + ((bookingId == null) ? 0 : bookingId.hashCode());
		result = prime * result + ((carrierId == null) ? 0 : carrierId.hashCode());
		result = prime * result + ((forwarderId == null) ? 0 : forwarderId.hashCode());
		result = prime * result + ((payload == null) ? 0 : payload.hashCode());
		result = prime * result + ((sequenceNumber == null) ? 0 : sequenceNumber.hashCode());
		result = prime * result + ((shipperId == null) ? 0 : shipperId.hashCode());
		result = prime * result + ((version == null) ? 0 : version.hashCode());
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
		BookingDetail other = (BookingDetail) obj;
		if (audit == null) {
			if (other.audit != null)
				return false;
		} else if (!audit.equals(other.audit))
			return false;
		if (bookingId == null) {
			if (other.bookingId != null)
				return false;
		} else if (!bookingId.equals(other.bookingId))
			return false;
		if (carrierId == null) {
			if (other.carrierId != null)
				return false;
		} else if (!carrierId.equals(other.carrierId))
			return false;
		if (forwarderId == null) {
			if (other.forwarderId != null)
				return false;
		} else if (!forwarderId.equals(other.forwarderId))
			return false;
		if (payload == null) {
			if (other.payload != null)
				return false;
		} else if (!payload.equals(other.payload))
			return false;
		if (sequenceNumber == null) {
			if (other.sequenceNumber != null)
				return false;
		} else if (!sequenceNumber.equals(other.sequenceNumber))
			return false;
		if (shipperId == null) {
			if (other.shipperId != null)
				return false;
		} else if (!shipperId.equals(other.shipperId))
			return false;
		if (version == null) {
			if (other.version != null)
				return false;
		} else if (!version.equals(other.version))
			return false;
		return true;
	}
	
}
