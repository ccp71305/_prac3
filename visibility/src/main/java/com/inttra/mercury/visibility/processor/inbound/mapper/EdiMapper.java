package com.inttra.mercury.visibility.processor.inbound.mapper;

import com.google.common.base.Strings;
import com.inttra.mercury.visibility.model.DateFormat;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.model.containerEvent.EmptyIndicatorCode;
import com.inttra.mercury.visibility.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.model.containerEvent.Reference;
import com.inttra.mercury.visibility.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.model.containerEvent.TransportationDate;
import com.inttra.mercury.visibility.model.containerEvent.TransportationDateType;
import com.inttra.mercury.visibility.model.containerEvent.TransportationDetail;
import com.inttra.mercury.visibility.model.containerEvent.TransportationLocation;
import com.inttra.mercury.visibility.model.containerEvent.VesselDetail;
import com.inttra.mercury.visibility.processor.inbound.model.Date;
import com.inttra.mercury.visibility.processor.inbound.model.EdiContainerEvent;
import com.inttra.mercury.visibility.processor.inbound.model.EquipmentDetail;
import com.inttra.mercury.visibility.processor.inbound.model.Identifier;
import com.inttra.mercury.visibility.processor.inbound.model.Location;
import com.inttra.mercury.visibility.processor.inbound.model.Participant;
import com.inttra.mercury.visibility.processor.inbound.model.Transportation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;

import javax.ws.rs.HEAD;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

//Todo: Consider add warning statements while mapping
@Slf4j
public abstract class EdiMapper implements InboundToSubmissionMapper {
    public static final String CARRIER_BOOKING_REFERENCE = "CarrierBookingReference";
    public static final String BILL_OF_LADING_NUMBER = "BillOfLadingNumber";
    public static final String SEAL_NUMBER = "SealNumber";
    public static final String CUSTOMER = "Customer";
    public static final String IMO_NUMBER = "ImoNumber";
    public static final String MMSI_Number = "MmsiNumber";

    @Override
    public Optional<ContainerEventSubmission> map(EdiContainerEvent inboundContainerEvent) {
        ContainerEventSubmission containerEventSubmission = null;

        if (inboundContainerEvent != null) {
            containerEventSubmission = new ContainerEventSubmission();
            mapCarrier(inboundContainerEvent, containerEventSubmission);
            mapEventTypeCode(inboundContainerEvent, containerEventSubmission);
            mapEventDateTime(inboundContainerEvent, containerEventSubmission);
            mapEventLocation(inboundContainerEvent, containerEventSubmission);
            mapEquipmentDetails(inboundContainerEvent, containerEventSubmission);
            mapReferences(inboundContainerEvent, containerEventSubmission);
            mapRecipients(inboundContainerEvent, containerEventSubmission);
            mapTransportationDetails(inboundContainerEvent, containerEventSubmission);
            mapComments(inboundContainerEvent, containerEventSubmission);
        }

        return Optional.ofNullable(containerEventSubmission);
    }

    @Override
    public void mapCarrier(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        List<Participant> carriers = inboundContainerEvent.getParticipants();
        if (carriers == null ||
                carriers.isEmpty() ||
                carriers.get(0) == null ||
                carriers.get(0).getParticipantIdentifier() == null ||
                Strings.isNullOrEmpty(carriers.get(0).getParticipantIdentifier().getIdentifierValue())) {
            return;
        }
        Participant carrier = carriers.get(0);
        containerEventSubmission.setCarrierScac(carrier.getParticipantIdentifier().getIdentifierValue());
    }

    @Override
    public void mapEventTypeCode(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        containerEventSubmission.setEventTypeCode(inboundContainerEvent.getEventCode());
    }

    @Override
    public void mapEventDateTime(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        Date eventDate = inboundContainerEvent.getEventDate();
        if (eventDate == null ||
                Strings.isNullOrEmpty(eventDate.getDateFormat()) ||
                Strings.isNullOrEmpty(eventDate.getDateValue()) ) {
            return;
        }
        DateFormat dateFormat = EnumUtils.getEnum(DateFormat.class, eventDate.getDateFormat());
        containerEventSubmission.setEventDateTime(new com.inttra.mercury.visibility.model.Date(eventDate.getDateValue(), dateFormat));
    }

    @Override
    public void mapEventLocation(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        Location inboundLocation = inboundContainerEvent.getEventLocation();
        if (inboundLocation == null ||
                inboundLocation.getLocationIdentifier() == null ||
                Strings.isNullOrEmpty(inboundLocation.getLocationIdentifier().getIdentifierValue())) {
            return;
        }
        com.inttra.mercury.visibility.model.containerEvent.Location eventLocation = new com.inttra.mercury.visibility.model.containerEvent.Location();
        eventLocation.setName(inboundLocation.getLocationName());
        eventLocation.setIdentifierType(LocationIdentifierType.UnlocOrAlias);
        eventLocation.setIdentifierValue(inboundLocation.getLocationIdentifier().getIdentifierValue());
        containerEventSubmission.setEventLocation(eventLocation);
    }

    @Override
    public void mapEquipmentDetails(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        EquipmentDetail inboundEquipmentDetail = inboundContainerEvent.getEquipmentDetail();
        if (inboundEquipmentDetail != null) {
            com.inttra.mercury.visibility.model.containerEvent.EquipmentDetail equipmentDetail = new com.inttra.mercury.visibility.model.containerEvent.EquipmentDetail();
            equipmentDetail.setEquipmentReference(inboundEquipmentDetail.getEquipmentIdentifier());
            if (inboundEquipmentDetail.getEquipmentTypeIdentifier() != null) {
                equipmentDetail.setEquipmentSizeTypeCode(inboundEquipmentDetail.getEquipmentTypeIdentifier().getIdentifierValue());
            }
            if (inboundEquipmentDetail.getEquipmentStatus() != null) {
                equipmentDetail.setEmptyIndicatorCode(EnumUtils.getEnum(EmptyIndicatorCode.class, inboundEquipmentDetail.getEquipmentStatus()));
            }
            if (inboundContainerEvent.getReferences() != null) {
                equipmentDetail.setSealNumbers(
                        inboundContainerEvent.getReferences()
                                .stream()
                                .filter( reference -> {
                                    return reference != null &&
                                            SEAL_NUMBER.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType());
                                })
                                .map(reference -> reference.getReferenceIdentifier().getIdentifierValue())
                                .collect(Collectors.toSet())
                );
            }
            containerEventSubmission.setEquipmentDetails(equipmentDetail);
        }
    }

    @Override
    public void mapReferences(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        if (inboundContainerEvent.getReferences() != null) {
            containerEventSubmission.setReferences(
                    inboundContainerEvent.getReferences()
                            .stream()
                            .filter(Objects::nonNull)
                            .map(inboundReference -> {
                                Reference reference = null;
                                Identifier inboundIdentifier = inboundReference.getReferenceIdentifier();
                                if (inboundIdentifier != null &&
                                        inboundIdentifier.getIdentifierType() != null) {
                                    switch (inboundIdentifier.getIdentifierType()) {
                                        case CARRIER_BOOKING_REFERENCE:
                                            reference = new Reference();
                                            reference.setReferenceValue(inboundIdentifier.getIdentifierValue());
                                            reference.setReferenceType(ReferenceType.CarrierBookingReference);
                                            break;
                                        case BILL_OF_LADING_NUMBER:
                                            reference = new Reference();
                                            reference.setReferenceValue(inboundIdentifier.getIdentifierValue());
                                            reference.setReferenceType(ReferenceType.BillOfLadingNumber);
                                            break;
                                    }
                                }
                                return reference;
                            })
                            .filter(Objects::nonNull)
                            .collect(Collectors.toSet())
            );
        }
    }

    @Override
    public void mapRecipients(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        if (inboundContainerEvent.getReferences() != null) {
            containerEventSubmission.setRecipients(
                    inboundContainerEvent
                            .getReferences()
                            .stream()
                            .filter( reference -> {
                                return reference != null &&
                                        CUSTOMER.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType());
                            })
                            .map(reference -> reference.getReferenceIdentifier().getIdentifierValue())
                            .collect(Collectors.toSet())
            );
        }
    }

    @Override
    public void mapTransportationDetails(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        Transportation inboundTransportation = inboundContainerEvent.getTransportation();
        if (inboundTransportation == null) {
            return;
        }
        TransportationDetail transportationDetail = new TransportationDetail();
        transportationDetail.setVoyageNumber(inboundTransportation.getVoyageNumber());

        mapVesselDetail(inboundTransportation, transportationDetail);
        mapTransportationLocations(inboundTransportation, transportationDetail);

        containerEventSubmission.setTransportationDetails(transportationDetail);
    }

    void mapVesselDetail(Transportation inboundTransportation, TransportationDetail transportationDetail) {
        VesselDetail vesselDetail = new VesselDetail();
        vesselDetail.setVesselName(inboundTransportation.getVesselName());
        vesselDetail.setVesselOperator(inboundTransportation.getVesselOperator());
        vesselDetail.setVesselCountryFlag(inboundTransportation.getVesselCountryFlag());
        if (inboundTransportation.getVesselIdentifier() != null) {
            if ( IMO_NUMBER.equalsIgnoreCase(inboundTransportation.getVesselIdentifier().getIdentifierType())) {
                vesselDetail.setImoNumber(inboundTransportation.getVesselIdentifier().getIdentifierValue());
            } else if ( MMSI_Number.equalsIgnoreCase(inboundTransportation.getVesselIdentifier().getIdentifierType())) {
                vesselDetail.setMmsiNumber(inboundTransportation.getVesselIdentifier().getIdentifierValue());
            }
        }
        transportationDetail.setVesselDetails(vesselDetail);
    }

    void mapTransportationLocations(Transportation inboundTransportation, TransportationDetail transportationDetail) {
        List<Location> inboundLocations = inboundTransportation.getTransportationLocations();
        if (inboundLocations == null || inboundLocations.isEmpty()) {
            return;
        }
        transportationDetail.setTransportationLocations(
                inboundLocations
                        .stream()
                        .filter(Objects::nonNull)
                        .map(inboundLocation -> {
                            TransportationLocation transportationLocation = new TransportationLocation();
                            transportationLocation.setName(inboundLocation.getLocationName());

                            if (inboundLocation.getLocationIdentifier() != null) {
                                transportationLocation.setIdentifierValue(inboundLocation.getLocationIdentifier().getIdentifierValue());
                                transportationLocation.setIdentifierType(LocationIdentifierType.UnlocOrAlias);
                            }

                            if (inboundLocation.getLocationType() != null) {
                                transportationLocation.setLocationType(EnumUtils.getEnum(LocationType.class, inboundLocation.getLocationType()));
                            }

                            mapTransportationLocationDates(inboundLocation, transportationLocation);

                            return transportationLocation;
                        })
                        .collect(Collectors.toSet())
        );
    }

    void mapTransportationLocationDates(Location inboundLocation, TransportationLocation transportationLocation) {
        List<Date> inboundLocationDates = inboundLocation.getLocationDates();
        if ( inboundLocationDates == null || inboundLocationDates.isEmpty()) {
            return;
        }
        transportationLocation.setTransportationDates(
                inboundLocationDates
                        .stream()
                        .filter(Objects::nonNull)
                        .map(inboundDate -> {
                            TransportationDate transportationDate = new TransportationDate();

                            if (inboundDate.getDateType() != null) {
                                transportationDate.setDateType(EnumUtils.getEnum(TransportationDateType.class, inboundDate.getDateType()));
                            }

                            com.inttra.mercury.visibility.model.Date date = new com.inttra.mercury.visibility.model.Date();
                            date.setDateValue(inboundDate.getDateValue());
                            if (inboundDate.getDateFormat() != null) {
                                date.setDateFormat(EnumUtils.getEnum(DateFormat.class, inboundDate.getDateFormat()));
                            }
                            transportationDate.setDateTime(date);
                            return transportationDate;
                        })
                        .collect(Collectors.toSet())
        );
    }

}
