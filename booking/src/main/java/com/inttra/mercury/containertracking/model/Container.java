package com.inttra.mercury.containertracking.model;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.util.CollectionSupport;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@ApiModel
@Data
public class Container {

	private List<ContainerTrackingEvent> events;
	private String carrierId;
	private String carrierReferenceNumber;
	private String inttraReferenceNumber;
	private String containerNumber;
	private String containerSizeCode;
	private Date latestEventDate;
	private String latestEventLocation;
	private List<String> sealNumbers;
	private ContainerTrackingEventMessage latestEvent;


	
	public Container(List<ContainerTrackingEvent> events) {
		this.events = events;
		this.carrierId =
				CollectionSupport.firstOrNull(events, ContainerTrackingEvent::getCarrierId);
		this.carrierReferenceNumber =
				CollectionSupport.firstOrNull(events, ContainerTrackingEvent::getCarrierReferenceNumber);
		this.inttraReferenceNumber =
				CollectionSupport.firstOrNull(events, ContainerTrackingEvent::getInttraReferenceNumber);
		this.containerNumber =
				CollectionSupport.firstOrNull(events, ContainerTrackingEvent::getEquipmentId);
		this.containerSizeCode =
				CollectionSupport.firstOrNull(events, ContainerTrackingEvent::getEquipmentTypeId);
		this.latestEventDate =
				CollectionSupport.lastOrNull(events, ContainerTrackingEvent::getLatestStatusDate);
		this.latestEventLocation =
				CollectionSupport.lastOrNull(events, ContainerTrackingEvent::getStatusLocationCode);
		this.sealNumbers =
				events.stream().map(ContainerTrackingEvent::getSealNumber)
						.filter(Objects::nonNull)
						.collect(Collectors.toList());
		this.latestEvent =
				CollectionSupport.lastOrNull(events, ContainerTrackingEvent::getPayload);
	}
}
