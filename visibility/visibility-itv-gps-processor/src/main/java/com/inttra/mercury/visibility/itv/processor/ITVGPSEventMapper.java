package com.inttra.mercury.visibility.itv.processor;

import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EmptyIndicatorCode;
import com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.Location;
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
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.itv.processor.model.EndLocation;
import com.inttra.mercury.visibility.itv.processor.model.GPSEvent;
import com.inttra.mercury.visibility.itv.processor.model.ITVEvent;
import com.inttra.mercury.visibility.itv.processor.model.StartLocation;
import com.inttra.mercury.visibility.itv.processor.model.Upsert;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;

import javax.inject.Inject;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
public class ITVGPSEventMapper {
    public static final String ITV_GPS_EVENT_CODE = "GPS";
    public static final String INTTRA_GPS_EVENT_CODE = "CI";


    @Inject
    public ITVGPSEventMapper() {

    }

    public ContainerEventSubmission map(ITVEvent itvEvent)  throws ProcessingException {
        if (itvEvent == null ||
                itvEvent.getUpserts() == null ||
                itvEvent.getUpserts().size() == 0
                || itvEvent.getUpserts().get(0) == null) {
            throw new ProcessingException("Inbound ITV message missing an UPSERT transaction");
        }

        ContainerEventSubmission containerEventSubmission = new ContainerEventSubmission();
        Upsert upsert = itvEvent.getUpserts().get(0);
        mapCarrier(upsert, containerEventSubmission);
        mapEventTypeCode(upsert, containerEventSubmission);
        mapEventDateTime(upsert, containerEventSubmission);
        mapEventLocation(upsert, containerEventSubmission);
        mapEquipmentDetails(upsert, containerEventSubmission);
        mapReferences(upsert, containerEventSubmission);
        mapTransportationDetails(upsert, containerEventSubmission);
        return containerEventSubmission;
    }

    protected void mapCarrier(Upsert upsert, ContainerEventSubmission containerEventSubmission) {
        containerEventSubmission.setCarrierScac(upsert.getCarrier().getScac());
    }

    protected void mapEventTypeCode(Upsert upsert, ContainerEventSubmission containerEventSubmission) {
        if (upsert.getEvents() != null && upsert.getEvents().size() > 0 && upsert.getEvents().get(0) != null) {
            GPSEvent gpsEvent = upsert.getEvents().get(0);
            if (ITV_GPS_EVENT_CODE.equalsIgnoreCase(gpsEvent.getCode())) {
                containerEventSubmission.setEventTypeCode(INTTRA_GPS_EVENT_CODE);
            } else {
                log.warn("Invalid ITV Event Code {}", gpsEvent.getCode());
            }
        }
    }

    protected void mapEventDateTime(Upsert upsert, ContainerEventSubmission containerEventSubmission) {
        if (upsert.getEvents() != null
                && upsert.getEvents().size() > 0
                && upsert.getEvents().get(0) != null) {
            Date eventDate = createInttraDateFromLocalDateTime(upsert.getEvents().get(0).getEventDateTime());
            containerEventSubmission.setEventDateTime(eventDate);
        }
    }

    protected void mapEventLocation(Upsert upsert, ContainerEventSubmission containerEventSubmission) {
        if (upsert.getTransportLeg() != null
                && upsert.getTransportLeg().getEndLocation() != null
                && Strings.isNotBlank(upsert.getTransportLeg().getEndLocation().getCode())) {
            Location eventLocation = new Location();
            eventLocation.setIdentifierType(LocationIdentifierType.UnlocOrAlias);
            eventLocation.setIdentifierValue(upsert.getTransportLeg().getEndLocation().getCode());
            containerEventSubmission.setEventLocation(eventLocation);
        }
    }

    protected void mapEquipmentDetails(Upsert upsert, ContainerEventSubmission containerEventSubmission) {
        if (upsert.getShipmentUnit() != null) {
            EquipmentDetail equipmentDetail = new EquipmentDetail();
            equipmentDetail.setEquipmentReference(upsert.getShipmentUnit().getEquipmentId());
            equipmentDetail.setEquipmentSizeTypeCode(upsert.getShipmentUnit().getShipmentDescription());
            equipmentDetail.setEmptyIndicatorCode(EmptyIndicatorCode.Laden);
            containerEventSubmission.setEquipmentDetails(equipmentDetail);
        }
    }

    protected void mapReferences(Upsert upsert, ContainerEventSubmission containerEventSubmission) {
        Set<Reference> references = new HashSet<>();
        if (Strings.isNotBlank(upsert.getBookingNumber())) {
            references.add(new Reference(ReferenceType.CarrierBookingReference, upsert.getBookingNumber(), false));
        }
        if (Strings.isNotBlank(upsert.getBillOfLading())) {
            references.add(new Reference(ReferenceType.BillOfLadingNumber, upsert.getBillOfLading(), false));
        }
        if (references.size() > 0) {
            containerEventSubmission.setReferences(references);
        }
    }

    protected void mapTransportationDetails(Upsert upsert, ContainerEventSubmission containerEventSubmission) {
        if (upsert.getEvents() != null
                && upsert.getEvents().size() > 0
                && upsert.getEvents().get(0) != null
                && upsert.getEvents().get(0).getGeoCoordinates() != null
                && upsert.getTransportLeg() != null &&
                upsert.getTransportLeg().getConveyance() != null) {

            VesselCoordinates vesselCoordinates = new VesselCoordinates();
            vesselCoordinates.setLatitude(upsert.getEvents().get(0).getGeoCoordinates().getLatitude());
            vesselCoordinates.setLongitude(upsert.getEvents().get(0).getGeoCoordinates().getLongitude());

            VesselDetail vesselDetail = new VesselDetail();
            vesselDetail.setVesselName(upsert.getTransportLeg().getConveyance().getName());
            vesselDetail.setImoNumber(upsert.getTransportLeg().getConveyance().getId());
            vesselDetail.setLastKnownCoordinates(vesselCoordinates);

            Set<TransportationLocation> transportationLocations = new HashSet<>();
            transportationLocations.add(createStartLocation(upsert.getTransportLeg().getStartLocation()));
            transportationLocations.add(createEmdLocation(upsert.getTransportLeg().getEndLocation()));

            TransportationDetail transportationDetail = new TransportationDetail();
            transportationDetail.setTransportationLocations(transportationLocations);
            transportationDetail.setVesselDetails(vesselDetail);

        }
    }

    protected TransportationLocation createStartLocation(StartLocation startLocation) {
        TransportationLocation startPort = null;
        if (startLocation != null) {
            startPort = new TransportationLocation();
            startPort.setIdentifierType(LocationIdentifierType.UnlocOrAlias);
            startPort.setIdentifierValue(startLocation.getCode());
            startPort.setLocationType(LocationType.PortOfLoad);
            if (startLocation.getEstimatedDepartureDate() != null) {
                Date date = createInttraDateFromLocalDateTime(startLocation.getEstimatedDepartureDate());
                TransportationDate transportationDate = new TransportationDate();
                transportationDate.setDateType(TransportationDateType.EstimatedDepartureDate);
                transportationDate.setDateTime(date);
                startPort.setTransportationDates(new HashSet<>(List.of(transportationDate)));
            }
        }
        return startPort;
    }

    protected TransportationLocation createEmdLocation(EndLocation endLocation) {
        TransportationLocation endPort = null;
        if (endLocation != null) {
            endPort = new TransportationLocation();
            endPort.setIdentifierType(LocationIdentifierType.UnlocOrAlias);
            endPort.setIdentifierValue(endLocation.getCode());
            endPort.setLocationType(LocationType.PortOfDischarge);
            if (endLocation.getEstimatedArrivalDate() != null) {
                Date date = createInttraDateFromLocalDateTime(endLocation.getEstimatedArrivalDate());
                TransportationDate transportationDate = new TransportationDate();
                transportationDate.setDateType(TransportationDateType.EstimatedArrivalDate);
                transportationDate.setDateTime(date);
                endPort.setTransportationDates(new HashSet<>(List.of(transportationDate)));
            }
        }
        return endPort;
    }

    protected Date createInttraDateFromLocalDateTime(LocalDateTime sourceDateTime) {
        if (sourceDateTime != null) {
            String eventDateValue = DateFormat.CCYYMMDDHHMM.toString(sourceDateTime);
            return new Date(eventDateValue, DateFormat.CCYYMMDDHHMM);
        } else {
            return null;
        }
    }

}
