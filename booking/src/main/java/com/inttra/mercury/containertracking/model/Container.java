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
	private String equipmentId;
	private String equipmentTypeId;
	private ContainerType equipmentType;
	private String sealNumber;
	private String latestStatusLocationCode;
	private Geography latestStatusLocation;
	private Date latestStatusDate;
	
	public Container(Booking booking, List<ContainerTrackingEventMessage> events) {
		this.events = events;
		this.carrierId = booking.calcCarrier().getPartyId();
		this.carrierReferenceNumber = booking.calcCarrierReferenceNumber();
		this.inttraReferenceNumber = booking.getInttraReferenceNumber();
		this.equipmentId = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getEquipmentId);
		this.equipmentTypeId = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getEquipmentTypeId);
		this.equipmentType = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getEquipmentType);
		this.sealNumber = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getSealNumber);
		this.latestStatusLocationCode = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getStatusLocationCode);
		this.latestStatusLocation = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getStatusLocation);
		this.latestStatusDate = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getStatusDate);
	}
}
