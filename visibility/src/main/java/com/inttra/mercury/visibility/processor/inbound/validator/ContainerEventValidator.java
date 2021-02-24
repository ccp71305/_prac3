package com.inttra.mercury.visibility.processor.inbound.validator;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.model.Date;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.model.containerEvent.Location;
import com.inttra.mercury.visibility.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.model.containerEvent.Reference;
import com.inttra.mercury.visibility.model.containerEvent.ReferenceType;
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

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.ws.rs.WebApplicationException;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
public class ContainerEventValidator {
    private static final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private static final Comparator<ConstraintViolation<?>> nameComparator = Comparator.comparing(cv -> cv.getConstraintDescriptor().getAnnotation().annotationType().getName());
    private static final Comparator<ConstraintViolation<?>> propertyPathComparator = Comparator.comparing(cv -> Objects.toString(cv.getPropertyPath(), ""));

    private final GeographyServiceImpl geographyService;
    private final NetworkParticipantServiceImpl networkParticipantService;
    private final ReferenceDataServiceImpl referenceDataService;

    @Inject
    public ContainerEventValidator(GeographyServiceImpl geographyService,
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
        validateConstraints(containerEventSubmission);
        NetworkParticipant carrier = validateCarrier(containerEventSubmission.getCarrierScac());
        Geography eventLocation = validateEventLocation(containerEventSubmission.getEventLocation(), carrier);
        ContainerType isoContainerType = validateContainerDetails(containerEventSubmission.getEquipmentDetails());
        Map<LocationType, Geography> transportationLocations = validateTransportationLocations(containerEventSubmission.getTransportationDetails(), carrier);
        validateEventDate(containerEventSubmission.getEventDateTime());
        validateEventCode(containerEventSubmission.getEventTypeCode());
        validateReferences(containerEventSubmission.getReferences());
        validateReferenceCount(containerEventSubmission);

        ContainerEventEnrichedProperties containerEventEnrichedProperties =
                ContainerEventEnrichedProperties.builder()
                .carrierNetworkParticipant(carrier)
                .eventLocationGeography(eventLocation)
                .isoContainerType(isoContainerType)
                .transportationLocationGeography(transportationLocations)
                .build();

        return ContainerEvent.builder()
                .containerEventSubmission(containerEventSubmission)
                .enrichedProperties(containerEventEnrichedProperties)
                .build();
    }

    private NetworkParticipant validateCarrier(String carrierScac) {
        if (isEmpty(carrierScac)) {
            throw new WebApplicationException("Carrier must be provided.", HttpStatus.SC_BAD_REQUEST);
        }
        Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByScacCode(carrierScac);
        if (networkParticipant.isEmpty()) {
            throw new WebApplicationException(String.format("Invalid Carrier Identifier %s found. Provide a valid carrier identifier.", carrierScac), HttpStatus.SC_NOT_FOUND);
        }
        return networkParticipant.get();
    }

    private Geography validateEventLocation(Location eventLocation, NetworkParticipant carrier) {
        return validateLocation("Event Location", eventLocation, carrier);
    }

    private ContainerType validateContainerDetails(EquipmentDetail containerDetails) {
        if (containerDetails == null || isEmpty(containerDetails.getEquipmentReference())) {
            throw new WebApplicationException("Container Number must be provided.", HttpStatus.SC_BAD_REQUEST);
        } else if (isEmpty(containerDetails.getEquipmentSizeTypeCode())) {
            throw new WebApplicationException("Container Size/Type Code must be provided.", HttpStatus.SC_BAD_REQUEST);
        }
        if (containerDetails.getSealNumbers() != null) {
            String sealError = containerDetails.getSealNumbers()
                    .stream()
                    .filter(this::isEmpty)
                    .map(sealNumber -> {
                        return String.format("Seal Number has an invalid value '%s'.", sealNumber);
                    })
                    .collect(Collectors.joining("\n"));

            if (!sealError.isEmpty()) {
                throw new WebApplicationException(sealError, HttpStatus.SC_BAD_REQUEST);
            }
        }

        Optional<ContainerType>  containerType = referenceDataService.getContainerGroupType(containerDetails.getEquipmentSizeTypeCode());
        if (containerType.isEmpty()) {
            throw new WebApplicationException(String.format("Container Size/Type Code %s is invalid. Only valid ISO codes are accepted.", containerDetails.getEquipmentSizeTypeCode()), HttpStatus.SC_BAD_REQUEST);
        }
        return containerType.get();
    }

    private Map<LocationType, Geography> validateTransportationLocations(TransportationDetail transportationDetails, NetworkParticipant carrier) {
        Map<LocationType, Geography>  validGeography = new ConcurrentHashMap<>();
        if (transportationDetails != null && transportationDetails.getTransportationLocations() != null) {
            for (TransportationLocation transportationLocation : transportationDetails.getTransportationLocations()) {
                if (transportationLocation != null) {
                    if (transportationLocation.getLocationType() == null) {
                        throw new WebApplicationException("Transportation Location - Location Type must be provided", HttpStatus.SC_BAD_REQUEST);
                    }
                    LocationType locationType = transportationLocation.getLocationType();
                    validGeography.put(locationType, validateLocation(locationType.name(), transportationLocation, carrier));
                    validateTransportationLocationDate(locationType.name(), transportationLocation.getTransportationDates());
                }
            }
        }
        return validGeography;
    }

    private void validateTransportationLocationDate(String locationType, Set<TransportationDate> transportationLocationDates) {
        if (transportationLocationDates == null || transportationLocationDates.isEmpty()) {
            return;
        }
        for (TransportationDate transportationLocationDate: transportationLocationDates) {
            if (transportationLocationDate.getDateType() == null) {
                throw new WebApplicationException(String.format("Transportation Location %s, date type must be provided when a date is provided", locationType), HttpStatus.SC_BAD_REQUEST);
            }
            String dateType = locationType + " - " + transportationLocationDate.getDateType() + ", date value";
            validateDate(dateType, transportationLocationDate.getDateTime());
        }
    }

    private Geography validateLocation(String locationType, Location location, NetworkParticipant carrier) {
        if (location == null ||
                location.getIdentifierType() == null ||
                isEmpty(location.getIdentifierValue())) {
            throw new WebApplicationException(String.format("%s must be provided.",locationType), HttpStatus.SC_BAD_REQUEST);
        } else if (LocationIdentifierType.CityName == location.getIdentifierType() ||
                LocationIdentifierType.SchedD == location.getIdentifierType()) {
            throw new WebApplicationException("INTTRA no longer supports Schedule D and K or CI codes. Only valid UN location codes or valid aliases registered in INTTRA must be provided.", HttpStatus.SC_BAD_REQUEST);
        }
        LocationIdentifierType locationIdentifierType = location.getIdentifierType();
        String locationIdentifierValue = location.getIdentifierValue();
        Optional<Geography> geography;
        switch (locationIdentifierType) {
            case UNLOC:
                geography = geographyService.getByLocationCode(locationIdentifierValue);
                break;
            case Alias:
                geography = geographyService.getByAliasAndOwnerId(locationIdentifierValue, carrier.getId());
                break;
            case UnlocOrAlias:
                geography = geographyService.getByAliasAndOwnerId(locationIdentifierValue, carrier.getId());
                if (geography.isEmpty()) {
                    geography = geographyService.getByLocationCode(locationIdentifierValue);
                }
                break;
            default:
                geography = Optional.empty();
                break;
        }
        if (geography.isEmpty()) {
            throw new WebApplicationException(String.format("%s - identifier %s with identifier type %s cannot be found", locationType, locationIdentifierValue, locationIdentifierType), HttpStatus.SC_NOT_FOUND);
        }
        return geography.get();
    }

    private void validateEventDate(Date date) {
        validateDate("Event Date", date);
    }

    private void validateDate(String dateType, Date date) {
        if (date == null ||  isEmpty(date.getDateValue()) || date.getDateFormat() == null) {
            throw new WebApplicationException(String.format("%s must be provided.", dateType), HttpStatus.SC_BAD_REQUEST);
        }
        try {
             date.getDateFormat().validateLocalDateTime(date.getDateValue());
        } catch (DateTimeParseException e) {
            throw new WebApplicationException(String.format("Invalid %s %s found. Provide a valid date.", dateType, date.getDateValue()), HttpStatus.SC_BAD_REQUEST);
        }
    }

    private void validateEventCode(String eventTypeCode) {
        if (isEmpty(eventTypeCode)) {
            throw new WebApplicationException("Event Type Code must be provided.", HttpStatus.SC_BAD_REQUEST);
        }
        //TODO: Service for validating Event Type Codes
    }

    private void validateReferences(Set<Reference> references) {
        if (references == null || references.isEmpty()) {
            throw new WebApplicationException("Either Carrier Booking Number or Bill of Lading Number must be provided. ", HttpStatus.SC_BAD_REQUEST);
        }
        Reference validReference = references
                .stream()
                .filter(reference -> {
                    return ReferenceType.CarrierBookingReference == reference.getReferenceType() ||
                            ReferenceType.BillOfLadingNumber == reference.getReferenceType();
                })
                .findFirst()
                .orElse(null);
        if (validReference == null) {
            throw new WebApplicationException("Either Carrier Booking Number or Bill of Lading Number must be provided. ", HttpStatus.SC_BAD_REQUEST);
        }
        String referenceError = references
                .stream()
                .filter(reference -> isEmpty(reference.getReferenceValue()))
                .map(reference -> {
                    return String.format("Reference %s has an invalid value '%s'", reference.getReferenceType(), reference.getReferenceValue());
                })
                .collect(Collectors.joining("\n"));

        if (!referenceError.isEmpty()) {
            throw new WebApplicationException(referenceError, HttpStatus.SC_BAD_REQUEST);
        }
    }

    private void validateReferenceCount(ContainerEventSubmission containerEventSubmission) {
        int recipientCount = (containerEventSubmission.getRecipients() != null)
                ? containerEventSubmission.getRecipients().size() : 0;
        int sealCount = (containerEventSubmission.getEquipmentDetails() != null &&
                containerEventSubmission.getEquipmentDetails().getSealNumbers() != null)
                ? containerEventSubmission.getEquipmentDetails().getSealNumbers().size() : 0;
        int totalReferences = containerEventSubmission.getReferences().size() + recipientCount + sealCount;
        if (totalReferences > 9) {
            throw new WebApplicationException(String.format("A total of 9 References, Seal Numbers, and Recipients can be provided. Found %s.", totalReferences), HttpStatus.SC_BAD_REQUEST);
        }
    }

    private boolean isEmpty(String value) {
        return value == null || "".equalsIgnoreCase(value.trim());
    }

    private void validateConstraints(ContainerEventSubmission containerEventSubmission) {
        Set<ConstraintViolation<ContainerEventSubmission>> cvs = validator.validate(containerEventSubmission);
        String errors = cvs.stream()
                .sorted(nameComparator.thenComparing(propertyPathComparator))
                .map(cv -> cv.getPropertyPath() + " " + cv.getMessage())
                .collect(Collectors.joining("\n"));
        if (!isEmpty(errors)) {
            throw new WebApplicationException(errors, HttpStatus.SC_BAD_REQUEST);
        }
    }

}
