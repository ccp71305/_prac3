package com.inttra.mercury.visibility.common.model.external;


import com.inttra.mercury.common.schema.visibility.export.v1.ExportCoreHeaderType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportPISETransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransLocType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.SETransLocDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocVesselType;
import com.inttra.mercury.visibility.common.model.ContainerTrackingEvent;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.EventClassifierCode;
import com.inttra.mercury.visibility.common.model.FullEmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.TransportationDate;
import com.inttra.mercury.visibility.common.model.TransportationDetail;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel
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
    private Geography eventLocation;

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
    private Date transactionDate;

    public ContainerTrackingEventMessage(String carrierScac, ContainerTrackingEvent containerTrackingEvent) {
        this.carrierScac = carrierScac;
        ObjectPopulator objectPopulator = new ObjectPopulator();
        objectPopulator.populateFieldsFrom(containerTrackingEvent);
    }

    @Override
    public int compareTo(ContainerTrackingEventMessage other) {
        if (eventDateTime == null || other == null || other.eventDateTime == null) {
            throw new IllegalStateException("Missing required fields for comparison: " + eventDateTime + " " + other + " " + other.eventDateTime);
        }
        return eventDateTime.getDateValue().compareTo(other.eventDateTime.getDateValue());
    }

    private class ObjectPopulator {

        public void populateFieldsFrom(ContainerTrackingEvent containerTrackingEvent) {
            inttraBookingReference = containerTrackingEvent.getBkInttraReferenceNumber() != null ? containerTrackingEvent.getBkInttraReferenceNumber() : containerTrackingEvent.getSiInttraReferenceNumber();
            carrierBookingReference = containerTrackingEvent.getBookingNumber();
            billOfLadingNumber = containerTrackingEvent.getBillOfLading();

            ExportSEPartInt messagePayload = containerTrackingEvent.getMessage();
            ExportCoreHeaderType header = messagePayload.getHeader();
            if (null != header) {
                populateTransactionDate(header);
            }
            ExportSEPartInt.Transactions transactions = messagePayload.getTransactions();
            ExportPISETransactionType exportPISETransactionType = transactions.getTransaction();
            PISETransactionContentType piseTransactionContentType = exportPISETransactionType.getContent();
            PISETransactionDetailsType piseTransactionDetailsType = piseTransactionContentType.getDetails();
            PISETransactionPropertiesType piseTransactionPropertiesType = piseTransactionContentType.getProperties();

            if (piseTransactionPropertiesType != null) {
                PISETransLocType piseTransLocType = piseTransactionPropertiesType.getTransport();
                populateCarriageData(piseTransLocType);
                populateTransportationDetails(piseTransLocType);
            }
            if (piseTransactionDetailsType != null) {
                equipmentReference = piseTransactionDetailsType.getEquipmentIdentifier();
                equipmentSizeTypeCode = piseTransactionDetailsType.getEquipmentSizeType().getCode().getValue();
                populateFullEmptyIndicatorCode(piseTransactionDetailsType);
                populateEventDetails(piseTransactionDetailsType);
            }
        }

        private void populateTransactionDate(ExportCoreHeaderType header) {
            SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmm");
            Date date = new Date();
            date.setDateFormat(DateFormat.CCYYMMDDHHMM);

            if (null == header.getDateTimeStamp()) {
                date.setDateValue(formatter.format(new Date()));
            } else {
                java.util.Date javaDate = header.getDateTimeStamp().toGregorianCalendar().getTime();
                date.setDateValue(formatter.format(javaDate));
            }
            transactionDate = date;
        }

        private void populateTransportationDetails(PISETransLocType piseTransLocType) {
            if (piseTransLocType != null) {
                PISETransLocLocationsType piseTransLocLocationsType = piseTransLocType.getLocations();
                if (piseTransLocLocationsType != null) {
                    List<PISETransLocLocationType> piseTransLocLocationTypes = piseTransLocLocationsType.getLocationDetails();
                    if (piseTransLocLocationTypes != null) {
                        for (PISETransLocLocationType piseTransLocLocationType : piseTransLocLocationTypes) {
                            String locationType = piseTransLocLocationType.getLocationType().value().value();
                            String unLocationCode = piseTransLocLocationType.getLocation().getLocationIdentifier().getValue();
                            List<TransportationDate> transportationDates = populateTransportationDates(piseTransLocLocationType);
                            transportationDetails.add(new TransportationDetail(locationType, unLocationCode, transportationDates));
                        }
                    }
                }
            }
        }

        private List<TransportationDate> populateTransportationDates(PISETransLocLocationType piseTransLocLocationType) {
            List<TransportationDate> transportationDates = new ArrayList<>();
            List<SETransLocDateDetailsType> seTransLocDateDetailsTypes = piseTransLocLocationType.getLocationDates().getDate();
            if (seTransLocDateDetailsTypes != null) {
                for (SETransLocDateDetailsType seTransLocDateDetailsType : seTransLocDateDetailsTypes) {
                    DateFormat dateFormat = DateFormat.valueOf(seTransLocDateDetailsType.getFormat().value());
                    Date transportationDateTime = new Date(seTransLocDateDetailsType.getValue(), dateFormat);
                    String transportationDateType = seTransLocDateDetailsType.getType().value();
                    TransportationDate transportationDate = new TransportationDate(transportationDateType, transportationDateTime);
                    transportationDates.add(transportationDate);
                }
            }
            return transportationDates;
        }

        private void populateEventDetails(PISETransactionDetailsType piseTransactionDetailsType) {
            PIEventDetailsType piEventDetailsType = piseTransactionDetailsType.getEventDetails();
            PIEventType piEventType = piEventDetailsType.getEventType();
            if (piEventType != null) {
                eventTypeCode = piEventType.getEventCode().getValue();
                eventTypeDescription = piEventType.getDescription();
                eventClassifierCode = EventClassifierCode.fromEventTypeCode(eventTypeCode);
            }
            eventLocation = new Geography();
            eventLocation.setUnLocode(piEventDetailsType.getEventLocation().getLocationIdentifier().getValue());
            populateEventDate(piEventDetailsType);
        }

        private void populateCarriageData(PISETransLocType piseTransLocType) {
            if (piseTransLocType != null) {
                TransLocCarriageType transLocCarriageType = piseTransLocType.getCarriage();
                if (transLocCarriageType != null) {
                    TransLocVesselType transLocVesselType = transLocCarriageType.getVessel();
                    if (transLocVesselType != null) {
                        vesselName = transLocVesselType.getVesselName();
                        vesselIMONumber = transLocVesselType.getLloydsCode();
                    }
                    voyageNumber = transLocCarriageType.getConveyanceNumber();
                }
            }
        }

        private void populateFullEmptyIndicatorCode(PISETransactionDetailsType piseTransactionDetailsType) {
            if (piseTransactionDetailsType.getFullIndicator() != null) {
                if (IndicatorTypeValues.TRUE == piseTransactionDetailsType.getFullIndicator()) {
                    emptyIndicatorCode = FullEmptyIndicatorCode.L;
                    emptyIndicatorCodeDescription = FullEmptyIndicatorCode.L.getDescription();
                } else if (IndicatorTypeValues.FALSE == piseTransactionDetailsType.getFullIndicator()) {
                    emptyIndicatorCode = FullEmptyIndicatorCode.E;
                    emptyIndicatorCodeDescription = FullEmptyIndicatorCode.E.getDescription();
                }
            }
        }

        private void populateEventDate(PIEventDetailsType piEventDetailsType) {
            List<PIEventDateType> piEventDateTypes = piEventDetailsType.getEventDate();
            for (PIEventDateType piEventDateType : piEventDateTypes) {
                if (PIEventDateTypeValues.EVENT_DATE == piEventDateType.getType()) {
                    DateFormat dateFormat = DateFormat.valueOf(piEventDateType.getFormat().value());
                    eventDateTime = new Date(piEventDateType.getValue(), dateFormat);
                }
            }
        }
    }
}
