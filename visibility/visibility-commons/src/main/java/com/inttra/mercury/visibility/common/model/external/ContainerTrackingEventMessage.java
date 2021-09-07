package com.inttra.mercury.visibility.common.model.external;


import com.fasterxml.jackson.annotation.JsonIgnore;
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
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationLocation;
import com.inttra.mercury.visibility.common.model.containerEvent.VesselDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.ContainerEventEnrichedPropertiesConverter;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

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
    @JsonIgnore
    private LocalDateTime transactionDate;

    public ContainerTrackingEventMessage(String carrierScac, ContainerTrackingEvent containerTrackingEvent) {
        this.carrierScac = carrierScac;
        ContainerTrackingEventObjectPopulator objectPopulator = new ContainerTrackingEventObjectPopulator();
        objectPopulator.populateFieldsFrom(containerTrackingEvent);
    }

    public ContainerTrackingEventMessage(ContainerEvent containerEvent) {
        ContainerEventObjectPopulator objectPopulator = new ContainerEventObjectPopulator();
        objectPopulator.populateFieldsFrom(containerEvent);
    }

    @Override
    public int compareTo(ContainerTrackingEventMessage other) {
        if (eventDateTime == null || other == null || other.eventDateTime == null) {
            throw new IllegalStateException("Missing required fields for comparison: " + eventDateTime + " " + other + " " + other.eventDateTime);
        }
        return eventDateTime.getDateValue().compareTo(other.eventDateTime.getDateValue());
    }

    private class ContainerTrackingEventObjectPopulator {

        public void populateFieldsFrom(ContainerTrackingEvent containerTrackingEvent) {
            inttraBookingReference = containerTrackingEvent.getBkInttraReferenceNumber() != null ? containerTrackingEvent.getBkInttraReferenceNumber() : containerTrackingEvent.getSiInttraReferenceNumber();
            carrierBookingReference = containerTrackingEvent.getBookingNumber();
            billOfLadingNumber = containerTrackingEvent.getBillOfLading();

            ExportSEPartInt messagePayload = containerTrackingEvent.getMessage();
            ExportCoreHeaderType header = messagePayload.getHeader();
            if (header != null) {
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
            if (header.getDateTimeStamp() == null) {
                transactionDate = LocalDateTime.now();
            } else {
                transactionDate = header.getDateTimeStamp().toGregorianCalendar().toZonedDateTime().toLocalDateTime();
            }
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

    private class ContainerEventObjectPopulator {

        public void populateFieldsFrom(ContainerEvent containerEvent) {
            ContainerEventSubmission containerEventSubmission = containerEvent.getContainerEventSubmission();
            ContainerEventEnrichedProperties containerEventEnrichedProperties = containerEvent.getEnrichedProperties();
            if (containerEventSubmission != null && containerEventEnrichedProperties != null) {
                populateCarrierScac(containerEventEnrichedProperties.getCarrierNetworkParticipant());
                carrierBookingReference = containerEvent.getBookingNumber();
                billOfLadingNumber = containerEvent.getBillOfLading();
                inttraBookingReference = containerEvent.getBkInttraReferenceNumber() != null ? containerEvent.getBkInttraReferenceNumber() : containerEvent.getSiInttraReferenceNumber();
                equipmentReference = containerEvent.getEquipmentIdentifier();
                populateContainerType(containerEventEnrichedProperties.getIsoContainerType());
                populateSealNumber(containerEventSubmission.getEquipmentDetails());
                populateEventType(containerEvent.getContainerEventSubmission().getEquipmentDetails());

            }
            transactionDate = containerEvent.getCreatedDate().toLocalDateTime();

            com.inttra.mercury.visibility.common.model.containerEvent.TransportationDetail transportationDetail = containerEvent.getContainerEventSubmission().getTransportationDetails();
            populateVesselDetails(transportationDetail);
            populateTransportationDetails(transportationDetail, containerEvent.getEnrichedProperties());

            ExportSEPartInt messagePayload = containerTrackingEvent.getMessage();
            ExportSEPartInt.Transactions transactions = messagePayload.getTransactions();
            ExportPISETransactionType exportPISETransactionType = transactions.getTransaction();
            PISETransactionContentType piseTransactionContentType = exportPISETransactionType.getContent();
            PISETransactionDetailsType piseTransactionDetailsType = piseTransactionContentType.getDetails();
            PISETransactionPropertiesType piseTransactionPropertiesType = piseTransactionContentType.getProperties();

            if (piseTransactionDetailsType != null) {
                equipmentReference = piseTransactionDetailsType.getEquipmentIdentifier();
                equipmentSizeTypeCode = piseTransactionDetailsType.getEquipmentSizeType().getCode().getValue();
                populateFullEmptyIndicatorCode(piseTransactionDetailsType);
                populateEventDetails(piseTransactionDetailsType);
            }
        }

        private void populateCarrierScac(NetworkParticipant carrierNetworkParticipant) {
            if (carrierNetworkParticipant != null) {
                carrierScac = carrierNetworkParticipant.getScacCode();
            }
        }

        private void populateContainerType(ContainerType isoContainerType) {
            if (isoContainerType != null) {
                equipmentSizeTypeCode = isoContainerType.getTypeCode();
                equipmentSizeTypeDescription = isoContainerType.getDescription();
            }
        }

        private void populateSealNumber(EquipmentDetail equipmentDetail) {
            if (equipmentDetail != null && equipmentDetail.getSealNumbers() != null) {
                sealNumber = equipmentDetail.getSealNumbers()
                        .stream()
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElse(null);
            }
        }

        private void populateEventType(EquipmentDetail equipmentDetail) {
            if (equipmentDetail != null && equipmentDetail.getSealNumbers() != null) {
                sealNumber = equipmentDetail.getSealNumbers()
                        .stream()
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElse(null);
            }
        }
        private void populateVesselDetails(com.inttra.mercury.visibility.common.model.containerEvent.TransportationDetail transportationDetail) {
            if (transportationDetail != null) {
                voyageNumber = transportationDetail.getVoyageNumber();
                VesselDetail vesselDetails = transportationDetail.getVesselDetails();
                if (vesselDetails != null) {
                    vesselName = vesselDetails.getVesselName();
                    vesselIMONumber = vesselDetails.getImoNumber();
                }
            }
        }

        private void populateTransportationDetails(com.inttra.mercury.visibility.common.model.containerEvent.TransportationDetail transportationDetail,
                                                   ContainerEventEnrichedProperties enrichedProperties) {
            if (transportationDetail != null &&
                    transportationDetail.getTransportationLocations() != null &&
                    enrichedProperties != null &&
                    enrichedProperties.getTransportationLocationGeography() != null) {
                transportationDetail.getTransportationLocations()
                        .stream()
                        .filter(transportationLocation -> !transportationLocation.isIgnoreForOutbound())
                        .forEach(transportationLocation -> {
                            String locationType = transportationLocation.getLocationType().name();
                            String unLocationCode = enrichedProperties.getTransportationLocationGeography().getOrDefault(transportationLocation.getLocationType(), new Geography()).getUnLocode();
                            List<TransportationDate> transportationDates = populateTransportationDates(transportationLocation.getTransportationDates(), enrichedProperties);
                            transportationDetails.add(new TransportationDetail(locationType, unLocationCode, transportationDates));
                        });
            }
        }

        private List<TransportationDate> populateTransportationDates(Set<com.inttra.mercury.visibility.common.model.containerEvent.TransportationDate> transportationDates, ContainerEventEnrichedProperties enrichedProperties) {
            return (transportationDates == null)
                    ? Collections.emptyList()
                    : transportationDates
                        .stream()
                        .filter(transportationDate -> !transportationDate.isIgnoreForOutbound())
                        .map(transportationDate -> {
                            return new TransportationDate(transportationDate.getDateType().name(), transportationDate.getDateTime());
                        })
                        .collect(Collectors.toList());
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
