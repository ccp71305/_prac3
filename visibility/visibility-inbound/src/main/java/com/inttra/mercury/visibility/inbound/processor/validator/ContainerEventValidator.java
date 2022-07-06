package com.inttra.mercury.visibility.inbound.processor.validator;

import com.google.inject.Inject;
import com.inttra.mercury.visibility.common.model.Date;
import com.inttra.mercury.visibility.common.model.DateFormat;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventEnrichedProperties;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.EquipmentDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.Location;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationIdentifierType;
import com.inttra.mercury.visibility.common.model.containerEvent.LocationType;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDate;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationDetail;
import com.inttra.mercury.visibility.common.model.containerEvent.TransportationLocation;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyResolutionService;
import com.inttra.mercury.visibility.common.networkservices.geography.model.Geography;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.referencedata.ContainerTypeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.StatusEventCodeService;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.visibility.common.networkservices.referencedata.model.StatusEventCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpStatus;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.ws.rs.WebApplicationException;
import java.time.format.DateTimeParseException;
import java.util.Collections;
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

    private final GeographyResolutionService geographyResolutionService;
    private final ParticipantService participantService;
    private final ContainerTypeService containerTypeService;
    private final StatusEventCodeService statusEventCodeService;

    @Inject
    public ContainerEventValidator(GeographyResolutionService geographyResolutionService,
                                   ParticipantService participantService,
                                   ContainerTypeService containerTypeService,
                                   StatusEventCodeService statusEventCodeService) {
        this.geographyResolutionService = geographyResolutionService;
        this.participantService = participantService;
        this.containerTypeService = containerTypeService;
        this.statusEventCodeService = statusEventCodeService;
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
        StatusEventCode statusEventCode = validateEventCode(containerEventSubmission.getEventTypeCode());
        validateReferences(containerEventSubmission.getReferences());
        Set<NetworkParticipant> recipients = validateRecipients(carrier, containerEventSubmission.getRecipients());

        ContainerEventEnrichedProperties containerEventEnrichedProperties =
                ContainerEventEnrichedProperties.builder()
                        .carrierNetworkParticipant(carrier)
                        .statusEventCode(statusEventCode)
                        .eventLocationGeography(eventLocation)
                        .isoContainerType(isoContainerType)
                        .transportationLocationGeography(transportationLocations)
                        .requestedRecipients(recipients)
                        .build();

        return ContainerEvent.builder()
                .containerEventSubmission(containerEventSubmission)
                .enrichedProperties(containerEventEnrichedProperties)
                .bookingNumber(containerEventSubmission.getReferences()
                        .stream()
                        .filter(reference -> ReferenceType.CarrierBookingReference == reference.getReferenceType()
                                && !reference.isIgnoreForOutbound())
                        .map(reference -> reference.getReferenceValue().toUpperCase())
                        .findFirst()
                        .orElse(null))
                .billOfLading(containerEventSubmission.getReferences()
                        .stream()
                        .filter(reference -> ReferenceType.BillOfLadingNumber == reference.getReferenceType() &&
                                !reference.isIgnoreForOutbound())
                        .map(reference -> reference.getReferenceValue().toUpperCase())
                        .findFirst()
                        .orElse(null))
                .equipmentIdentifier(containerEventSubmission.getEquipmentDetails().getEquipmentReference().toUpperCase())
                .build();
    }

    private NetworkParticipant validateCarrier(String carrierScac) {
        if (isEmpty(carrierScac)) {
            throw new WebApplicationException("Carrier must be provided.", HttpStatus.SC_BAD_REQUEST);
        }

        // When service throws WebApplicationException then treat as RuntimeException
        // i.e. Content may be valid but unable to tell at this time.
        // Retry is expected.
        Optional<NetworkParticipant> networkParticipant;
        try {
            networkParticipant = participantService.resolveInttraOwnedAlias(carrierScac);
        } catch (WebApplicationException webApplicationException) {
            throw new RuntimeException("Failed to process Network Participant Request", webApplicationException);
        }
        // If empty, then message is invalid.
        return networkParticipant
                .orElseThrow(() -> new WebApplicationException(String.format("Invalid Carrier Identifier %s found. Provide a valid carrier identifier.", carrierScac), HttpStatus.SC_NOT_FOUND));
    }

    private Geography validateEventLocation(Location eventLocation, NetworkParticipant carrier) {
        return validateLocation("Event Location", eventLocation, carrier);
    }

    private ContainerType validateContainerDetails(EquipmentDetail containerDetails) {
        if (containerDetails == null || isEmpty(containerDetails.getEquipmentReference())) {
            throw new WebApplicationException("Container Number must be provided.", HttpStatus.SC_BAD_REQUEST);
        } else if (isEmpty(containerDetails.getEquipmentSizeTypeCode())) {
            throw new WebApplicationException("Container Type must be provided.", HttpStatus.SC_BAD_REQUEST);
        } else if (containerDetails.getEmptyIndicatorCode() == null) {
            throw new WebApplicationException("Container Full/Empty Indicator must be provided.", HttpStatus.SC_BAD_REQUEST);
        }
        if (containerDetails.getSealNumbers() != null) {
            containerDetails.setSealNumbers(
                    containerDetails.getSealNumbers().stream().filter(seal -> !isEmpty(seal)).collect(Collectors.toSet())
            );
        }

        // When service throws WebApplicationException then treat as RuntimeException
        // i.e. Content may be valid but unable to tell at this time.
        // Retry is expected.

        Optional<ContainerType>  containerType;
        try {
            containerType = containerTypeService.getContainerGroupType(containerDetails.getEquipmentSizeTypeCode());
        } catch (WebApplicationException webApplicationException) {
            throw new RuntimeException("Failed to process Container Type Request", webApplicationException);
        }
        return containerType.orElseGet(() -> {
                log.warn("Container Size/Type Code {} is invalid. Only valid ISO codes are accepted.", containerDetails.getEquipmentSizeTypeCode());
                return null;
        });
    }

    private Map<LocationType, Geography> validateTransportationLocations(TransportationDetail transportationDetails, NetworkParticipant carrier) {
        Map<LocationType, Geography> validGeography = new ConcurrentHashMap<>();
        if (transportationDetails != null && transportationDetails.getTransportationLocations() != null) {
            transportationDetails
                    .getTransportationLocations()
                    .stream()
                    .filter(Objects::nonNull)
                    .forEach(transportationLocation -> {
                        LocationType locationType = transportationLocation.getLocationType();
                        Geography validGeo = validateTransportationLocation(transportationLocation, carrier);
                        if (validGeo == null) {
                            transportationLocation.setIgnoreForOutbound(true);
                        } else {
                            validGeography.put(locationType, validGeo);
                            validateTransportationLocationDate(locationType.name(), transportationLocation.getTransportationDates());
                        }
                    });
        }
        return validGeography;
    }

    private Geography validateTransportationLocation(TransportationLocation transportationLocation, NetworkParticipant carrier) {
        Geography validGeo = null;
        if (transportationLocation.getLocationType() != null) {
            try {
                validGeo = validateLocation(transportationLocation.getLocationType().name(), transportationLocation, carrier);
            } catch (WebApplicationException e) {
                log.warn("Failed geography validation - {}", e.getMessage());
            }
        }
        return validGeo;
    }

    private void validateTransportationLocationDate(String locationType, Set<TransportationDate> transportationLocationDates) {
        if (transportationLocationDates == null) {
            return;
        }
        transportationLocationDates.parallelStream()
                .forEach(transportationLocationDate -> {
                    if (transportationLocationDate.getDateType() == null) {
                        log.warn("Transportation Location {}, date type must be provided when a date is provided", locationType);
                        transportationLocationDate.setIgnoreForOutbound(true);
                    } else {
                        String dateType = locationType + " - " + transportationLocationDate.getDateType();
                        try {
                            validateDate(dateType, transportationLocationDate.getDateTime());
                            transportationLocationDate.setIgnoreForOutbound(false);
                        } catch (WebApplicationException e) {
                            transportationLocationDate.setIgnoreForOutbound(true);
                        }
                    }
                });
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

        // When service throws WebApplicationException then treat as RuntimeException
        // i.e. Content may be valid but unable to tell at this time.
        // Retry is expected.
        try {
            switch (locationIdentifierType) {
                case UNLOC:
                    geography = geographyResolutionService.getGeographyByUnlocCode(locationIdentifierValue);
                    break;
                case Alias:
                    geography = geographyResolutionService.getGeographyByAliasAndOwner(locationIdentifierValue, carrier.getId());
                    break;
                case UnlocOrAlias:
                    geography = geographyResolutionService.getGeographyByAliasAndOwner(locationIdentifierValue, carrier.getId());
                    if (geography.isEmpty()) {
                        geography = geographyResolutionService.getGeographyByUnlocCode(locationIdentifierValue);
                    }
                    break;
                default:
                    geography = Optional.empty();
                    break;
            }
        } catch (WebApplicationException webApplicationException) {
            throw new RuntimeException("Failed to process Geography Request", webApplicationException);
        }
        return geography.orElseThrow(() -> new WebApplicationException(String.format("%s - identifier %s with identifier type %s cannot be found", locationType, locationIdentifierValue, locationIdentifierType), HttpStatus.SC_NOT_FOUND));
    }

    private void validateEventDate(Date date) {
        validateDate("Event Date", date);
    }

    private void validateDate(String dateType, Date date) {
        if (date == null ||  isEmpty(date.getDateValue()) || date.getDateFormat() == null) {
            throw new WebApplicationException(String.format("%s must have a valid date value and date format.", dateType), HttpStatus.SC_BAD_REQUEST);
        }
        try {
            int dateLength = date.getDateValue().length();
            if (dateLength == 8) {
                date.setDateFormat(DateFormat.CCYYMMDD);
            } else if (dateLength == 12) {
                date.setDateFormat(DateFormat.CCYYMMDDHHMM);
            } else if (dateLength == 14) {
                date.setDateFormat(DateFormat.CCYYMMDDHHMMSS);
            } else {
                log.warn("Date validation failure for {} with date value {} and format {}: Invalid Date format for given date value.", dateType, date.getDateValue(), date.getDateFormat());
                throw new WebApplicationException(String.format("Invalid %s with date value %s with format %s found. Provide a valid date and format.", dateType, date.getDateValue(), date.getDateFormat()), HttpStatus.SC_BAD_REQUEST);
            }
            date.getDateFormat().validateLocalDateTime(date.getDateValue());
        } catch (DateTimeParseException e) {
            log.warn("Date validation failure for {} with date value {} and format {}: {}", dateType, date.getDateValue(), date.getDateFormat(), e.getMessage());
            throw new WebApplicationException(String.format("Invalid %s with date value %s found. Provide a valid date.", dateType, date.getDateValue()), HttpStatus.SC_BAD_REQUEST);
        }
    }

    private StatusEventCode validateEventCode(String eventTypeCode) {
        if (isEmpty(eventTypeCode)) {
            throw new WebApplicationException("Event Type Code must be provided.", HttpStatus.SC_BAD_REQUEST);
        }
        return statusEventCodeService.getStatusEventCode(eventTypeCode)
                .orElseThrow(() -> new WebApplicationException(String.format("Event Type Code '%s' is not valid.", eventTypeCode), HttpStatus.SC_BAD_REQUEST));
    }

    private void validateReferences(Set<Reference> references) {
        Reference validReference = null;
        if (references != null) {
            // flag invalid references.
            references.forEach(reference -> {
                reference.setIgnoreForOutbound(isEmpty(reference.getReferenceValue()));
            });
            validReference = references
                    .stream()
                    .filter(reference -> {
                        return (!reference.isIgnoreForOutbound()) &&
                                (ReferenceType.CarrierBookingReference == reference.getReferenceType() ||
                                ReferenceType.BillOfLadingNumber == reference.getReferenceType());
                    })
                    .findFirst()
                    .orElse(null);
        }
        if (validReference == null) {
            throw new WebApplicationException("Either Carrier Booking Number or Bill of Lading Number must be provided. ", HttpStatus.SC_BAD_REQUEST);
        }
    }

    @Deprecated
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

    private Set<NetworkParticipant> validateRecipients(NetworkParticipant carrier, Set<String> recipients) {
        if (recipients == null) {
            return Collections.emptySet();
        }
        return recipients.stream()
                .filter(StringUtils::isNotBlank)
                .map(String::trim)
                .map(recipient -> {
                    NetworkParticipant networkParticipant;
                    try {
                        networkParticipant = participantService.resolveAliasByInttraCompanyId(carrier.getInttraCompanyId(), recipient)
                                .orElse(participantService.getByInntraCompanyId(recipient).orElse(null));
                    } catch (Exception exception) {
                        networkParticipant = null;
                    }
                    if (networkParticipant == null) {
                        log.warn("{} is not a valid Shared Alias, Alias, or INTTRA Company ID. Skipping recipient", recipient);
                    }
                    return networkParticipant;
                })
                .filter((Objects::nonNull))
                .collect(Collectors.toSet());
    }
}