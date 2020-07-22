package com.inttra.mercury.visibility.model;

import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.visibility.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.networkservices.referencedata.model.ContainerType;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;
import java.util.stream.Collectors;

@ApiModel
@Data
@Deprecated
public class Container implements Comparable<Container> {

    public static final String ESTIMATED_EVENT_CODE = "PZ";

    private List<ContainerTrackingEventMessage> events;
    private String carrierId;
    private String carrierScac;
    private String carrierName;
    private String billOfLading;
    private String bookingNumber;
    private String carrierReferenceNumber;
    private String inttraReferenceNumber;
    private String equipmentId;
    private String equipmentTypeId;
    private ContainerType equipmentType;
    private String sealNumber;
    private String latestStatusLocationCode;
    private Geography latestStatusLocation;
    private Date latestStatusDate;

    public Container(List<ContainerTrackingEventMessage> events) {
        this.events = events;
        List<ContainerTrackingEventMessage> actualEvents = events.stream().filter(e -> !ESTIMATED_EVENT_CODE.equals(e.getStatusCode())).collect(Collectors.toList());
        this.inttraReferenceNumber = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getInttraReferenceNumber);
        this.carrierId = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getCarrierId);
        this.billOfLading = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getBillOfLading);
        this.bookingNumber = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getBookingNumber);
        this.carrierReferenceNumber = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getCarrierReferenceNumber);
        this.equipmentId = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getEquipmentId);
        this.equipmentTypeId = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getEquipmentTypeId);
        this.equipmentType = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getEquipmentType);
        this.sealNumber = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getSealNumber);
        this.latestStatusLocationCode = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getStatusLocationCode);
        this.latestStatusLocation = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getStatusLocation);
        this.latestStatusDate = CollectionSupport.firstOrNull(actualEvents, ContainerTrackingEventMessage::getStatusDate);
    }

    @Override
    public int compareTo(Container other) {
        if (latestStatusDate == null || other == null || other.latestStatusDate == null
            || latestStatusLocation == null || other.latestStatusLocation == null
            || latestStatusLocation.getLocationName() == null || other.latestStatusLocation.getLocationName() == null) {
            throw new IllegalStateException("Missing latestStatusDate or latestStatusLocation fields for comparison.");
        }
        int result = latestStatusDate.getDateValue().compareTo(other.latestStatusDate.getDateValue());
        if (result == 0) {
            result = latestStatusLocation.getLocationName().compareTo(other.latestStatusLocation.getLocationName());
        }
        return result;
    }
}
