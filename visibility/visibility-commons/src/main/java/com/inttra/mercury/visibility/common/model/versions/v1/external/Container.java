package com.inttra.mercury.visibility.common.model.versions.v1.external;

import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.networkservices.geography.model.GeographyWithoutSubdivision;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "Container_v1")
public class Container implements Comparable<Container> {
    public static final String ESTIMATED_EVENT_CODE = "PZ";

    private List<ContainerTrackingEventMessage> events;
    private String carrierScac;
    private String billOfLadingNumber;
    private String carrierBookingReference;
    private String inttraBookingReference;
    private String equipmentReference;
    private String equipmentSizeTypeCode;
    private String equipmentSizeTypeDescription;
    private String sealNumber;
    //todo: Remove once verified
    private String latestEventLocationCode;
    private GeographyWithoutSubdivision latestEventLocation;
    private Date latestEventDateTime;

    public Container(List<ContainerTrackingEventMessage> events) {
        this.events = events;
        List<ContainerTrackingEventMessage> actualEvents = events.stream().filter(e -> !ESTIMATED_EVENT_CODE.equals(e.getEventTypeCode())).collect(Collectors.toList());
        this.inttraBookingReference = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getInttraBookingReference);
        this.carrierScac = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getCarrierScac);
        this.billOfLadingNumber = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getBillOfLadingNumber);
        this.carrierBookingReference = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getCarrierBookingReference);
        this.equipmentReference = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getEquipmentReference);
        this.equipmentSizeTypeCode = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getEquipmentSizeTypeCode);
        this.equipmentSizeTypeDescription = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getEquipmentSizeTypeDescription);
        this.sealNumber = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getSealNumber);
        this.latestEventLocation = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getEventLocation);
        this.latestEventDateTime = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getEventDateTime);
    }

    @Override
    public int compareTo(Container other) {
        int result = Comparator.nullsFirst(Date::compareTo).compare(latestEventDateTime, other.latestEventDateTime);
        return result == 0 ? Comparator.nullsFirst(GeographyWithoutSubdivision::compareTo).compare(latestEventLocation, other.latestEventLocation) : result;
    }
}

