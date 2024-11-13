package com.inttra.mercury.visibility.common.model.versions.v1.external;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.EventClassifierCode;
import com.inttra.mercury.visibility.common.model.FullEmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.TransportationDetail;
import com.inttra.mercury.visibility.common.networkservices.geography.model.GeographyWithoutSubdivision;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "ContainerTrackingEventMessage_v1")
public class ContainerTrackingEventMessage implements Comparable<ContainerTrackingEventMessage> {

    @ApiModelProperty(value = "SCAC of the Carrier reporting the event. For e.g. HLCU for Hapag Lloyd.")
    private String carrierScac;

    @ApiModelProperty("The identifier for a shipment / booking, which is issued by and is unique within each of the carriers.")
    private String carrierBookingReference;

    @ApiModelProperty("Bill of lading number is an identifier that links to a shipment. Bill of Lading is the legal document issued to the customer, which confirms the carrier's receipt of the cargo from the customer acknowledging goods being shipped and specifying the terms of delivery.")
    private String billOfLadingNumber;

    @ApiModelProperty(value = "Unique identifier for a shipment / booking issued by INTTRA.")
    private String inttraBookingReference;

    @ApiModelProperty("The unique identifier for the equipment, which should follow the BIC ISO Container Identification Number where possible.")
    private String equipmentReference;

    @ApiModelProperty("ISO Size Type Code associated with the equiment")
    private String equipmentSizeTypeCode;

    @ApiModelProperty("ISO Size Type description associated with the equiment")
    private String equipmentSizeTypeDescription;

    @ApiModelProperty("Seal Number associated with the equipment")
    private String sealNumber;

    @ApiModelProperty("Unique identifier for Event Type Code.")
    private String eventTypeCode;

    @ApiModelProperty("Description associated with the event type. E.g. \"Vessel Arrival\"")
    private String eventTypeDescription;

    @ApiModelProperty("The local date and time, when the event took place or is scheduled to take place.")
    private Date eventDateTime;

    @ApiModelProperty("The location where the event took place or is scheduled to take place. UN Location Code will be provided. E.g. USNYC for New York.")
    private GeographyWithoutSubdivision eventLocation;

    @ApiModelProperty("Code indicating if the event is an Actual (\"ACT\")or an Estimated (\"EST\") event.")
    private EventClassifierCode eventClassifierCode;

    @ApiModelProperty("Code to denote whether the equipment is empty or laden.")
    private FullEmptyIndicatorCode emptyIndicatorCode;

    @ApiModelProperty("Code description to denote whether the equipment is empty or laden.")
    private String emptyIndicatorCodeDescription;

    @ApiModelProperty("Name of the vessel associated with equipment's movement.")
    private String vesselName;

    @ApiModelProperty("IMO Number of the vessel associated with the equipment's movement.")
    private String vesselIMONumber;

    @ApiModelProperty("Number of voyage asscociated with equipment's movement.")
    private String voyageNumber;

    @ApiModelProperty("Transportation details.")
    private List<TransportationDetail> transportationDetails = new ArrayList<>();

    @ApiModelProperty(value = "Transaction date.", hidden = true)
    @JsonIgnore
    private LocalDateTime transactionDate;

    @ApiModelProperty(value = "Either comments from carrier or external tracking URL for container")
    private List<String> comments;

    @Override
    public int compareTo(ContainerTrackingEventMessage other) {
        if (eventDateTime == null || other == null || other.eventDateTime == null) {
            throw new IllegalStateException("Missing required fields for comparison: " + eventDateTime + " " + other);
        }
        return eventDateTime.getDateValue().compareTo(other.eventDateTime.getDateValue());
    }
}

