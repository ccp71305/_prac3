package com.inttra.mercury.visibility.model.external;

import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.visibility.model.Date;
import com.inttra.mercury.visibility.networkservices.geography.model.Geography;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * TODO: merge with internal container object
 */
@ApiModel
@Data
@NoArgsConstructor
public class Container implements Comparable<Container> {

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
        this.inttraBookingReference = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getInttraBookingReference);
        this.carrierScac = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getCarrierScac);
        this.billOfLadingNumber = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getBillOfLadingNumber);
        this.carrierBookingReference = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getCarrierBookingReference);
        this.equipmentReference = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getEquipmentReference);
        this.equipmentSizeTypeCode = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getEquipmentSizeTypeCode);
        this.equipmentSizeTypeDescription = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getEquipmentSizeTypeDescription);
        this.sealNumber = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getSealNumber);
        this.latestEventLocation = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getEventLocation);
        this.latestEventDateTime = CollectionSupport.lastOrNull(events, ContainerTrackingEventMessage::getEventDateTime);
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
