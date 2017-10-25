package com.inttra.mercury.booking.model;

import java.util.Set;
import java.util.stream.Collectors;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.Auditable;
import com.inttra.mercury.booking.dynamodb.Versioned;
import com.inttra.mercury.util.CollectionSupport;

public class Booking implements Versioned, Auditable {
	
	public static final String CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX = "carrierId_carrierReferenceNumber";
	
	public static final String SUBMITTER_ID_SHIPMENT_ID_INDEX = "submitterId_shipmentId";
			
	private String bookingId;
	
	private Integer version;
	
	private Audit audit;
	
	private String parentBookingId;
	
	private String path;
	
	private String carrierId;
	
	private String shipperId;
	
	private String forwarderId;
	
	private String submitterId;
	
	private String shipmentId;
	
	private String carrierReferenceNumber;
	
	public Booking() {
		super();
	}

	@DynamoDBHashKey
	public String getBookingId() {
		return bookingId;
	}

	public void setBookingId(String bookingId) {
		this.bookingId = bookingId;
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
	public String getParentBookingId() {
		return parentBookingId;
	}

	public void setParentBookingId(String parentBookingId) {
		this.parentBookingId = parentBookingId;
	}

	@DynamoDBAttribute
	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}
	
	@DynamoDBIndexHashKey(globalSecondaryIndexName = CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
	public String getCarrierId() {
		return carrierId;
	}

	public void setCarrierId(String carrierId) {
		this.carrierId = carrierId;
	}

	@DynamoDBAttribute
	public String getShipperId() {
		return shipperId;
	}

	public void setShipperId(String shipperId) {
		this.shipperId = shipperId;
	}

	@DynamoDBAttribute
	public String getForwarderId() {
		return forwarderId;
	}

	public void setForwarderId(String forwarderId) {
		this.forwarderId = forwarderId;
	}

	@DynamoDBIndexHashKey(globalSecondaryIndexName = SUBMITTER_ID_SHIPMENT_ID_INDEX)
	public String getSubmitterId() {
		return submitterId;
	}

	@DynamoDBAttribute
	public void setSubmitterId(String submitterId) {
		this.submitterId = submitterId;
	}

	@DynamoDBIndexRangeKey(globalSecondaryIndexName = SUBMITTER_ID_SHIPMENT_ID_INDEX)
	public String getShipmentId() {
		return shipmentId;
	}

	public void setShipmentId(String shipmentId) {
		this.shipmentId = shipmentId;
	}

	@DynamoDBIndexRangeKey(globalSecondaryIndexName = CARRIER_ID_CARRIER_REFERENCE_NUMBER_INDEX)
	public String getCarrierReferenceNumber() {
		return carrierReferenceNumber;
	}

	public void setCarrierReferenceNumber(String carrierReferenceNumber) {
		this.carrierReferenceNumber = carrierReferenceNumber;
	}

	public Set<String> calcCarrierCounterParties() {
		return CollectionSupport.list(getShipperId(), getForwarderId()).stream().filter(x -> x != null).collect(Collectors.toSet());
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((audit == null) ? 0 : audit.hashCode());
		result = prime * result + ((bookingId == null) ? 0 : bookingId.hashCode());
		result = prime * result + ((carrierId == null) ? 0 : carrierId.hashCode());
		result = prime * result + ((forwarderId == null) ? 0 : forwarderId.hashCode());
		result = prime * result + ((parentBookingId == null) ? 0 : parentBookingId.hashCode());
		result = prime * result + ((path == null) ? 0 : path.hashCode());
		result = prime * result + ((shipperId == null) ? 0 : shipperId.hashCode());
		result = prime * result + ((submitterId == null) ? 0 : submitterId.hashCode());
		result = prime * result + ((version == null) ? 0 : version.hashCode());
		return result;
	}
	
	public BookingState calcState() {
		return null;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Booking other = (Booking) obj;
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
		if (parentBookingId == null) {
			if (other.parentBookingId != null)
				return false;
		} else if (!parentBookingId.equals(other.parentBookingId))
			return false;
		if (path == null) {
			if (other.path != null)
				return false;
		} else if (!path.equals(other.path))
			return false;
		if (shipperId == null) {
			if (other.shipperId != null)
				return false;
		} else if (!shipperId.equals(other.shipperId))
			return false;
		if (submitterId == null) {
			if (other.submitterId != null)
				return false;
		} else if (!submitterId.equals(other.submitterId))
			return false;
		if (version == null) {
			if (other.version != null)
				return false;
		} else if (!version.equals(other.version))
			return false;
		return true;
	}
	
}
