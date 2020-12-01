package com.inttra.mercury.visibility.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.visibility.model.Date;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.model.containerEvent.Location;
import com.inttra.mercury.visibility.model.containerEvent.LocationIdentifier;
import com.inttra.mercury.visibility.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.model.containerEvent.TransportationDate;
import com.inttra.mercury.visibility.model.containerEvent.TransportationDetail;
import com.inttra.mercury.visibility.model.containerEvent.TransportationLocation;
import com.inttra.mercury.visibility.networkservices.geography.GeographyServiceImpl;
import com.inttra.mercury.visibility.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.visibility.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.networkservices.referencedata.ReferenceDataServiceImpl;
import com.inttra.mercury.visibility.networkservices.referencedata.model.ContainerType;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpStatus;

import javax.ws.rs.WebApplicationException;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
public class ContainerEventValidationService {
    private final GeographyServiceImpl geographyService;
    private final NetworkParticipantServiceImpl networkParticipantService;
    private final ReferenceDataServiceImpl referenceDataService;

    @Inject
    public ContainerEventValidationService(GeographyServiceImpl geographyService,
                                           NetworkParticipantServiceImpl networkParticipantService,
                                           ReferenceDataServiceImpl referenceDataService) {
        this.geographyService = geographyService;
        this.networkParticipantService = networkParticipantService;
        this.referenceDataService = referenceDataService;
    }

    public ContainerEvent validate(ContainerEventSubmission containerEventSubmission) {
        if (containerEventSubmission == null) {
            throw new WebApplicationException("Container Event Request must be provided", HttpStatus.SC_BAD_REQUEST);
        }

        ContainerEventEnrichedProperties containerEventEnrichedProperties =
                ContainerEventEnrichedProperties.builder()
                .carrierNetworkParticipant(validateCarrier(containerEventSubmission.getCarrierScac()))
                .eventLocationGeography(validateEventLocation(containerEventSubmission.getEventLocation()))
                .isoContainerType(validateContainerDetails(containerEventSubmission.getContainerDetails()))
                .transportationLocationGeography(validateTransportationLocation(containerEventSubmission.getTransportationDetails()))
                .build();

        validateEventDate(containerEventSubmission.getEventDateTime());

        return ContainerEvent.builder()
                .containerEventSubmission(containerEventSubmission)
                .enrichedProperties(containerEventEnrichedProperties)
                .build();
    }

    private NetworkParticipant validateCarrier(String carrierScac) {
        if (Strings.isNullOrEmpty(carrierScac)) {
            throw new WebApplicationException("Carrier SCAC Code must be provided", HttpStatus.SC_BAD_REQUEST);
        }
        Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByScacCode(carrierScac);
        if (networkParticipant.isEmpty()) {
            throw new WebApplicationException(String.format("Carrier SCAC Code %s is invalid", carrierScac), HttpStatus.SC_NOT_FOUND);
        }
        return networkParticipant.get();
    }

    private Geography validateEventLocation(Location eventLocation) {
        if (eventLocation == null ) {
            throw new WebApplicationException("Event Location must be provided", HttpStatus.SC_BAD_REQUEST);
        }
        return validateLocationIdentifier("Event Location", eventLocation.getIdentifier());
    }

    private ContainerType validateContainerDetails(EquipmentDetail containerDetails) {
        if (containerDetails == null ) {
            throw new WebApplicationException("Container Details must be provided", HttpStatus.SC_BAD_REQUEST);
        }
        if (Strings.isNullOrEmpty(containerDetails.getEquipmentReference()) ) {
            throw new WebApplicationException("Container Details reference number (container identifier) must be provided", HttpStatus.SC_BAD_REQUEST);
        }
        if (Strings.isNullOrEmpty(containerDetails.getEquipmentSizeTypeCode()) ) {
            throw new WebApplicationException("Container Details ISO Container Size/Type must be provided", HttpStatus.SC_BAD_REQUEST);
        }
        Optional<ContainerType>  containerType = referenceDataService.getContainerGroupType(containerDetails.getEquipmentSizeTypeCode());
        if (containerType.isEmpty()) {
            throw new WebApplicationException(String.format("Container Details ISO Container Size/Type %s cannot be found", containerDetails.getEquipmentSizeTypeCode()), HttpStatus.SC_NOT_FOUND);
        }
        return containerType.get();
    }

    private List<Geography> validateTransportationLocation(TransportationDetail transportationDetails) {
        if (transportationDetails == null
                || transportationDetails.getTransportationLocations() == null
                || transportationDetails.getTransportationLocations().isEmpty()) {
            return null;
        }
        List<Geography> validGeography = new ArrayList<>();
        for (TransportationLocation transportationLocation : transportationDetails.getTransportationLocations()) {
            if (transportationLocation == null) {
                validGeography.add(null);
            } else {
                if (transportationLocation.getLocationType() == null) {
                    throw new WebApplicationException("Transportation Location - Location Type must be provided", HttpStatus.SC_BAD_REQUEST);
                }
                String locationType = transportationLocation.getLocationType().name();
                validGeography.add(validateLocationIdentifier(locationType, transportationLocation.getIdentifier()));
                validateTransportationLocationDate(locationType, transportationLocation.getTransportationDates());
            }
        }
        return validGeography;
    }

    private void validateTransportationLocationDate(String locationType, List<TransportationDate> transportationLocationDates) {
        if (transportationLocationDates == null || transportationLocationDates.isEmpty()) {
            return;
        }
        for (TransportationDate transportationLocationDate: transportationLocationDates) {
            if (transportationLocationDate.getTransportationDateType() == null) {
                throw new WebApplicationException(String.format("Transportation Location %s, date type must be provided when a date is provided", locationType), HttpStatus.SC_BAD_REQUEST);
            }
            String dateType = locationType + " - " + transportationLocationDate.getTransportationDateType().name();
            validateDate(dateType, transportationLocationDate.getTransportationDateTime());
        }
    }

    private Geography validateLocationIdentifier(String locationType, LocationIdentifier locationIdentifier) {
        if (locationIdentifier == null ) {
            throw new WebApplicationException(String.format("%s Identifier must be provided",locationType), HttpStatus.SC_BAD_REQUEST);
        }

        LocationIdentifierType eventLocationIdentifierType = locationIdentifier.getIdentifierType();
        String eventLocationIdentifierValue = locationIdentifier.getIdentifierValue();
        if (eventLocationIdentifierType == null || Strings.isNullOrEmpty(eventLocationIdentifierValue)) {
            throw new WebApplicationException(String.format("%s Identifier Type and Value must be provided", locationType), HttpStatus.SC_BAD_REQUEST);
        }

        Optional<Geography> geography;
        switch (eventLocationIdentifierType) {
            case UNLOC:
                geography = geographyService.getByLocationCode(eventLocationIdentifierValue);
                break;
            case Alias:
                geography = Optional.empty();
                break;
            case CityName:
                geography = Optional.empty();
                break;
            default:
                geography = Optional.empty();
                break;
        }
        if (geography.isEmpty()) {
            throw new WebApplicationException(String.format("%s - identifier %s with identifier type %s cannot be found", locationType, eventLocationIdentifierValue, eventLocationIdentifierType), HttpStatus.SC_NOT_FOUND);
        }
        return geography.get();
    }

    private void validateEventDate(Date date) {
        validateDate("Event Date", date);
    }

    private void validateDate(String dateType, Date date) {
        if (date == null || date.getDateValue() == null || date.getDateFormat() == null) {
            throw new WebApplicationException(String.format("%s must have a date value and date format", dateType), HttpStatus.SC_BAD_REQUEST);
        }
        try {
            date.getDateFormat().toLocalDateTime(date.getDateValue());
        } catch (DateTimeParseException e) {
            throw new WebApplicationException(String.format("%s date value %s does not match date format %s", dateType, date.getDateValue(), date.getDateFormat().name()), HttpStatus.SC_BAD_REQUEST);
        }
    }

}
