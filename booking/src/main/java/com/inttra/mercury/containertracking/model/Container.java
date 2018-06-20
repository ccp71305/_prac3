package com.inttra.mercury.containertracking.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.util.CollectionSupport;

import io.swagger.annotations.ApiModel;

@ApiModel
public class Container {

	private List<ContainerTrackingEvent> events = new ArrayList<ContainerTrackingEvent>();
	
	public Container(List<ContainerTrackingEvent> events) {
		this.events = events;
	}
	
	public String getCarrierId() {
		return CollectionSupport.firstOrNull(events, ContainerTrackingEvent::getCarrierId);
	}
	
	public String getCarrierReferenceNumber() {
		return CollectionSupport.firstOrNull(events, ContainerTrackingEvent::getCarrierReferenceNumber);
	}
	
	public String getInttraReferenceNumber() {
		return CollectionSupport.firstOrNull(events, ContainerTrackingEvent::getInttraReferenceNumber);
	}
	
	public String getEquipmentId() {
		return CollectionSupport.firstOrNull(events, ContainerTrackingEvent::getEquipmentId);
	}
	
	public String getEquipmentTypeId() {
		return CollectionSupport.firstOrNull(events.stream().map(x -> x.getPayload()).collect(Collectors.toList()), ContainerTrackingEventMessage::getEquipmentTypeId);
	}
	
	public Date getLatestStatusDate() {
		return CollectionSupport.lastOrNull(events.stream().map(x -> x.getPayload()).collect(Collectors.toList()), ContainerTrackingEventMessage::getStatusDate);
	}
	
	public String getLatestStatusLocationCode() {
		return CollectionSupport.lastOrNull(events.stream().map(x -> x.getPayload()).collect(Collectors.toList()), ContainerTrackingEventMessage::getStatusLocationCode);
	}
	
	public List<String> getSealNumbers() {
		return events.stream().map(x -> x.getPayload()).map(ContainerTrackingEventMessage::getSealNumber).filter(x -> x != null).collect(Collectors.toList());
	}
	
	public List<ContainerTrackingEventMessage> getEvents() {
		return events.stream().map(ContainerTrackingEvent::getPayload).collect(Collectors.toList());
	}

}
