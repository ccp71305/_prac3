package com.inttra.mercury.visibility.model;

import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.visibility.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.networkservices.referencedata.model.ContainerType;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

@ApiModel
@Data
@Deprecated
public class Container implements Comparable<Container> {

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
        this.inttraReferenceNumber = CollectionSupport.firstOrNull(events, ContainerTrackingEventMessage::getInttraReferenceNumber);
        this.carrierId = CollectionSupport.firstOrNull(events, ContainerTrackingEventMessage::getCarrierId);
        this.billOfLading = CollectionSupport.firstOrNull(events, ContainerTrackingEventMessage::getBillOfLading);
        this.bookingNumber = CollectionSupport.firstOrNull(events, ContainerTrackingEventMessage::getBookingNumber);
        this.carrierReferenceNumber = CollectionSupport.firstOrNull(events, ContainerTrackingEventMessage::getCarrierReferenceNumber);
        this.equipmentId = CollectionSupport.firstOrNull(events, ContainerTrackingEventMessage::getEquipmentId);
        this.equipmentTypeId = CollectionSupport.firstOrNull(events, ContainerTrackingEventMessage::getEquipmentTypeId);
        this.equipmentType = CollectionSupport.firstOrNull(events, ContainerTrackingEventMessage::getEquipmentType);
        this.sealNumber = CollectionSupport.firstOrNull(events, ContainerTrackingEventMessage::getSealNumber);
        this.latestStatusLocationCode = CollectionSupport.firstOrNull(events, ContainerTrackingEventMessage::getStatusLocationCode);
        this.latestStatusLocation = CollectionSupport.firstOrNull(events, ContainerTrackingEventMessage::getStatusLocation);
        this.latestStatusDate = CollectionSupport.firstOrNull(events, ContainerTrackingEventMessage::getStatusDate);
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
