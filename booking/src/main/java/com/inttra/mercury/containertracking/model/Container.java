package com.inttra.mercury.containertracking.model;

import java.util.List;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.util.CollectionSupport;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@ApiModel
@Data
public class Container {

	private List<ContainerTrackingEventMessage> events;
	private String carrierId;
	private String carrierReferenceNumber;
	private String inttraReferenceNumber;
	
	public Container(Booking booking, List<ContainerTrackingEventMessage> events) {
		this.events = events;
		this.carrierId = booking.calcCarrier().getPartyId();
		this.carrierReferenceNumber = booking.calcCarrierReferenceNumber();
		this.inttraReferenceNumber = booking.getInttraReferenceNumber();
	}
	
	public String getEquipmentId() {
		return CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getEquipmentId);
	}
	
	public ContainerType getEquipmentType() {
		return CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getEquipmentType);
	}
	
	public String getSealNumber() {
		return CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getSealNumber);
	}
	
	public String getLatestStatusLocationCode() {
		return CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getStatusLocationCode);
	}
	
	public Geography getLatestStatusLocation() {
		return CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getStatusLocation);
	}
	
	public Date getLatestStatusDate() {
		return CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getStatusDate);
	}
}
