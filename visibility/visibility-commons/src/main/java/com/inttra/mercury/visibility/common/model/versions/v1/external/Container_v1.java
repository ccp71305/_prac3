package com.inttra.mercury.visibility.common.model.versions.v1.external;

import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@ApiModel
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Container_v1 implements Comparable<Container_v1> {
    public static final String ESTIMATED_EVENT_CODE = "PZ";

    private List<ContainerTrackingEventMessage_v1> events;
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
    private Geography latestEventLocation;
    private Date latestEventDateTime;

    public Container_v1(List<ContainerTrackingEventMessage_v1> events) {
        this.events = events;
        List<ContainerTrackingEventMessage_v1> actualEvents = events.stream().filter(e -> !ESTIMATED_EVENT_CODE.equals(e.getEventTypeCode())).collect(Collectors.toList());
        this.inttraBookingReference = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage_v1::getInttraBookingReference);
        this.carrierScac = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage_v1::getCarrierScac);
        this.billOfLadingNumber = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage_v1::getBillOfLadingNumber);
        this.carrierBookingReference = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage_v1::getCarrierBookingReference);
        this.equipmentReference = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage_v1::getEquipmentReference);
        this.equipmentSizeTypeCode = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage_v1::getEquipmentSizeTypeCode);
        this.equipmentSizeTypeDescription = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage_v1::getEquipmentSizeTypeDescription);
        this.sealNumber = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage_v1::getSealNumber);
        this.latestEventLocation = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage_v1::getEventLocation);
        this.latestEventDateTime = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage_v1::getEventDateTime);
    }

    @Override
    public int compareTo(Container_v1 other) {
        int result = Comparator.nullsFirst(Date::compareTo).compare(latestEventDateTime, other.latestEventDateTime);
        return result == 0 ? Comparator.nullsFirst(Geography::compareTo).compare(latestEventLocation, other.latestEventLocation) : result;
    }
}

