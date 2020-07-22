package com.inttra.mercury.visibility.model.external;

import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.visibility.model.Date;
import com.inttra.mercury.visibility.networkservices.geography.model.Geography;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

/**
 * TODO: merge with internal container object
 */
@ApiModel
@Data
@NoArgsConstructor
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
    private String latestEventLocationCode;
    private Geography latestEventLocation;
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
        if (latestEventDateTime == null || other == null || other.latestEventDateTime == null
            || latestEventLocation == null || other.latestEventLocation == null
            || latestEventLocation.getLocationName() == null || other.latestEventLocation.getLocationName() == null) {
            throw new IllegalStateException("Missing latestEventDateTime or latestEventLocation fields for comparison.");
        }
        int result = latestEventDateTime.getDateValue().compareTo(other.latestEventDateTime.getDateValue());
        if (result == 0) {
            result = latestEventLocation.getLocationName().compareTo(other.latestEventLocation.getLocationName());
        }
        return result;
    }
}
