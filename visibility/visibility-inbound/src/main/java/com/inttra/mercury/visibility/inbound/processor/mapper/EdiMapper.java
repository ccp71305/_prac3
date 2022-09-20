package com.inttra.mercury.visibility.inbound.processor.mapper;

import com.google.common.base.Strings;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDate;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDateType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationLocation;
import com.inttra.mercury.visibility.common.model.containerEvent.VesselCoordinates;
import com.inttra.mercury.visibility.common.model.containerEvent.VesselDetail;
import com.inttra.mercury.visibility.inbound.processor.model.Date;
import com.inttra.mercury.visibility.inbound.processor.model.EdiContainerEvent;
import com.inttra.mercury.visibility.inbound.processor.model.EquipmentDetail;
import com.inttra.mercury.visibility.inbound.processor.model.Identifier;
import com.inttra.mercury.visibility.inbound.processor.model.InboundProcessConstants;
import com.inttra.mercury.visibility.inbound.processor.model.Location;
import com.inttra.mercury.visibility.inbound.processor.model.Participant;
import com.inttra.mercury.visibility.inbound.processor.model.Transportation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

//Todo: Consider add warning statements while mapping
@Slf4j
public abstract class EdiMapper implements InboundToSubmissionMapper {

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
        DateFormat dateFormat = getDateFormat("Event Date", eventDate.getDateFormat());
        containerEventSubmission.setEventDateTime(new com.inttra.mercury.visibility.common.model.Date(eventDate.getDateValue(), dateFormat));
    }

    @Override
    public void mapEventLocation(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        Location inboundLocation = inboundContainerEvent.getEventLocation();
        if (inboundLocation == null ||
                inboundLocation.getLocationIdentifier() == null ||
                Strings.isNullOrEmpty(inboundLocation.getLocationIdentifier().getIdentifierValue())) {
            return;
        }
        com.inttra.mercury.visibility.common.model.containerEvent.Location eventLocation = new com.inttra.mercury.visibility.common.model.containerEvent.Location();
        eventLocation.setName(inboundLocation.getLocationName());
        LocationIdentifierType eventLocationIdentifierType = getLocationIdentifierType("Event Location", inboundLocation.getLocationIdentifier().getIdentifierType());
        eventLocation.setIdentifierType(eventLocationIdentifierType);
        eventLocation.setIdentifierValue(inboundLocation.getLocationIdentifier().getIdentifierValue());
        containerEventSubmission.setEventLocation(eventLocation);
    }

    @Override
    public void mapEquipmentDetails(EdiContainerEvent inboundContainerEvent, ContainerEventSubmission containerEventSubmission) {
        EquipmentDetail inboundEquipmentDetail = inboundContainerEvent.getEquipmentDetail();
        if (inboundEquipmentDetail != null) {
            com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail equipmentDetail = new com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail();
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
                                            reference.getReferenceIdentifier() != null &&
                                            InboundProcessConstants.SEAL_NUMBER.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType());
                                })
                                .map(reference -> reference.getReferenceIdentifier().getIdentifierValue())
                                .filter(value -> !Strings.isNullOrEmpty(value))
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
                                        case InboundProcessConstants.CARRIER_BOOKING_REFERENCE:
                                            reference = new Reference();
                                            reference.setReferenceValue(inboundIdentifier.getIdentifierValue());
                                            reference.setReferenceType(ReferenceType.CarrierBookingReference);
                                            break;
                                        case InboundProcessConstants.BILL_OF_LADING_NUMBER:
                                            reference = new Reference();
                                            reference.setReferenceValue(inboundIdentifier.getIdentifierValue());
                                            reference.setReferenceType(ReferenceType.BillOfLadingNumber);
                                            break;
                                        case InboundProcessConstants.SEAL_NUMBER:
                                        case InboundProcessConstants.CUSTOMER:
                                            break;
                                        default:
                                            log.warn("EDI ID: {}, Document Control Number {}, Unknown reference type {} was provided. Ignoring reference ",
                                                    inboundContainerEvent.getEdiId(), inboundContainerEvent.getTransactionControlNumber(),
                                                    inboundIdentifier.getIdentifierType());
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
                                        reference.getReferenceIdentifier() != null &&
                                        InboundProcessConstants.CUSTOMER.equalsIgnoreCase(reference.getReferenceIdentifier().getIdentifierType());
                            })
                            .map(reference -> reference.getReferenceIdentifier().getIdentifierValue())
                            .filter(value -> !Strings.isNullOrEmpty(value))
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

        mapVesselDetail(inboundContainerEvent, transportationDetail);
        mapTransportationLocations(inboundTransportation, transportationDetail);

        containerEventSubmission.setTransportationDetails(transportationDetail);
    }

    void mapVesselDetail(EdiContainerEvent inboundContainerEvent, TransportationDetail transportationDetail) {
        Transportation inboundTransportation = inboundContainerEvent.getTransportation();
        VesselDetail vesselDetail = new VesselDetail();
        vesselDetail.setVesselName(inboundTransportation.getVesselName());
        vesselDetail.setVesselOperator(inboundTransportation.getVesselOperator());
        vesselDetail.setVesselCountryFlag(inboundTransportation.getVesselCountryFlag());
        if (inboundTransportation.getVesselIdentifier() != null) {
            if ( InboundProcessConstants.IMO_NUMBER.equalsIgnoreCase(inboundTransportation.getVesselIdentifier().getIdentifierType())) {
                vesselDetail.setImoNumber(inboundTransportation.getVesselIdentifier().getIdentifierValue());
            } else if ( InboundProcessConstants.MMSI_Number.equalsIgnoreCase(inboundTransportation.getVesselIdentifier().getIdentifierType())) {
                vesselDetail.setMmsiNumber(inboundTransportation.getVesselIdentifier().getIdentifierValue());
            } else {
                log.warn("EDI ID: {}, Document Control Number {}, Unknown Vessel Identifier Type {} was provided.",
                        inboundContainerEvent.getEdiId(), inboundContainerEvent.getTransactionControlNumber(),
                        inboundTransportation.getVesselIdentifier().getIdentifierType());
            }
        }
        if (inboundTransportation.getVesselCoordinates() != null) {
            if (!Strings.isNullOrEmpty(inboundTransportation.getVesselCoordinates().getLongitude())
                    && !Strings.isNullOrEmpty(inboundTransportation.getVesselCoordinates().getLatitude())) {
                VesselCoordinates vesselCoordinates = VesselCoordinates
                        .builder()
                        .latitude(inboundTransportation.getVesselCoordinates().getLatitude())
                        .longitude(inboundTransportation.getVesselCoordinates().getLongitude())
                        .build();
                vesselDetail.setLastKnownCoordinates(vesselCoordinates);
            } else {
                log.warn("EDI ID: {}, Document Control Number {}, Invalid Vessel Coordinates - Longitude: '{}' tLatitude: '{}'",
                        inboundContainerEvent.getEdiId(), inboundContainerEvent.getTransactionControlNumber(),
                        inboundTransportation.getVesselCoordinates().getLongitude(), inboundTransportation.getVesselCoordinates().getLatitude());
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

                            LocationType locationType = getLocationType(inboundLocation.getLocationType());
                            if (locationType == null) {
                                return null;
                            }
                            transportationLocation.setLocationType(locationType);

                            if (inboundLocation.getLocationIdentifier() != null) {
                                LocationIdentifierType locationIdentifierType = getLocationIdentifierType(inboundLocation.getLocationType(), inboundLocation.getLocationIdentifier().getIdentifierType());
                                transportationLocation.setIdentifierType(locationIdentifierType);
                                transportationLocation.setIdentifierValue(inboundLocation.getLocationIdentifier().getIdentifierValue());
                            }

                            mapTransportationLocationDates(inboundLocation, transportationLocation);

                            return transportationLocation;
                        })
                        .filter(Objects::nonNull)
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

                            TransportationDateType dateType = getTransportationDateType(inboundLocation.getLocationType(), inboundDate.getDateType());
                            transportationDate.setDateType(dateType);

                            String locationDescription = String.join("-", inboundLocation.getLocationType(), inboundDate.getDateType());
                            DateFormat dateFormat = getDateFormat(locationDescription, inboundDate.getDateFormat());

                            com.inttra.mercury.visibility.common.model.Date date = new com.inttra.mercury.visibility.common.model.Date();
                            date.setDateValue(inboundDate.getDateValue());
                            date.setDateFormat(dateFormat);

                            transportationDate.setDateTime(date);
                            return transportationDate;
                        })
                        .collect(Collectors.toSet())
        );
    }

    protected DateFormat getDateFormat(String dateType, String dateFormatValue) {
        DateFormat dateFormat = EnumUtils.getEnum(DateFormat.class, dateFormatValue);
        if (dateFormat == null) {
            log.warn("Could not find DateFormat matching {} for {}", dateFormatValue, dateType);
        }
        return dateFormat;
    }

    protected LocationIdentifierType getLocationIdentifierType(String locationType, String identifierType) {
        LocationIdentifierType locationIdentifierType = EnumUtils.getEnum(LocationIdentifierType.class, identifierType);
        if (locationIdentifierType == null) {
            log.warn("Could not find Location Identifier Type matching {} for {}", identifierType, locationType);
        }
        return locationIdentifierType;
    }

    protected LocationType getLocationType(String locationType) {
        LocationType validLocationType = EnumUtils.getEnum(LocationType.class, locationType);
        if (validLocationType == null) {
            log.warn("Could not find Location Type matching {}", locationType);
        }
        return validLocationType;
    }

    protected TransportationDateType getTransportationDateType(String locationType, String dateType) {
        TransportationDateType validDateType = EnumUtils.getEnum(TransportationDateType.class, dateType);
        if (validDateType == null) {
            log.warn("Could not find Transportation Location Date Type matching {} for {}", dateType, locationType);
        }
        return validDateType;
    }
}
