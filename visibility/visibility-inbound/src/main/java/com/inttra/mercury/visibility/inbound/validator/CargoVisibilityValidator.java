package com.inttra.mercury.visibility.inbound.validator;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.networkservices.geography.GeographyResolutionService;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.inbound.exception.CargoVisibilityPermissionException;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import jakarta.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Optional;

/**
 * Validator for cargo visibility requests
 */
@Slf4j
@Singleton
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class CargoVisibilityValidator {

    private static final String COMPONENT_CARGO_VISIBILITY_API = "cargo-visibility-api";
    private static final int MAX_REFERENCE_LENGTH = 35;

    // Error message constants
    private static final String ERROR_CARRIER_SCAC_REQUIRED = "carrierSCAC is required";
    private static final String ERROR_INVALID_CARRIER_SCAC = "Invalid carrier SCAC: %s";
    private static final String ERROR_AT_LEAST_ONE_REFERENCE_REQUIRED = "At least one of bookingNumber or billOfLadingNumber is required";
    private static final String ERROR_AT_LEAST_ONE_REFERENCE_NON_EMPTY = "At least one of bookingNumber or billOfLadingNumber must be non-empty";
    private static final String ERROR_BOOKING_NUMBER_LENGTH = "BookingNumber must not be greater than %d characters";
    private static final String ERROR_BOL_LENGTH = "BillOfLadingNumber must not be greater than %d characters";
    private static final String ERROR_BOTH_LOCATIONS_REQUIRED = "Both startLocationUnloc and endLocationUnloc must be provided when location information is included";
    private static final String ERROR_INVALID_UNLOC = "Invalid UNLOC Code : %s";

    private final ParticipantService participantService;
    private final GeographyResolutionService geographyResolutionService;
    private final EventLogHandler eventLogHandler;


    /**
     * Validate that the user has cargo visibility permission
     */
    public void validatePermission(InttraPrincipal actor, MetaData metaData) {
        if (!participantService.hasCargoVisibility(actor.getCompanyId())) {
            log.warn("Company {} does not have cargo visibility permissions", actor.getCompanyId());
            eventLogHandler.logEvent(metaData, null, COMPONENT_CARGO_VISIBILITY_API, false, new HashMap<>(), null);
            throw new CargoVisibilityPermissionException(actor.getCompanyId());
        }
    }

    /**
     * Validate a cargo visibility request
     */
    public void validateRequest(CargoVisibilityRequest request) {
        validateCarrierScac(request.getCarrierScac());
        validateReferences(request.getBookingNumber(), request.getBillOfLadingNumber());
        validateLocations(request);
    }

    /**
     * Validate carrier SCAC and return carrier info
     */
    public NetworkParticipant validateAndGetCarrier(String carrierScac) {
        Optional<NetworkParticipant> networkParticipant = participantService.getByScacCode(carrierScac.trim());
        if (networkParticipant.isEmpty()) {
            throw new IllegalArgumentException(String.format(ERROR_INVALID_CARRIER_SCAC, carrierScac));
        }
        return networkParticipant.get();
    }

    private void validateLocations(CargoVisibilityRequest request) {
        boolean hasStart = request.getStartLocationUnloc() != null && !request.getStartLocationUnloc().trim().isEmpty();
        boolean hasEnd = request.getEndLocationUnloc() != null && !request.getEndLocationUnloc().trim().isEmpty();

        // AC1: locations are optional — if neither provided, skip validation
        if (!hasStart && !hasEnd) {
            return;
        }

        // AC2: all-or-nothing — both must be present if either is provided
        if (hasStart != hasEnd) {
            throw new IllegalArgumentException(ERROR_BOTH_LOCATIONS_REQUIRED);
        }

        // AC3: validate each location is a valid UNECE Location code
        validateLocation(request.getStartLocationUnloc().trim());
        validateLocation(request.getEndLocationUnloc().trim());
    }

    /**
     * Validate carrier SCAC is provided
     */
    private void validateCarrierScac(String carrierScac) {
        if (carrierScac == null || carrierScac.trim().isEmpty()) {
            throw new IllegalArgumentException(ERROR_CARRIER_SCAC_REQUIRED);
        }
    }

    /**
     * Validate that at least one reference is provided and within length limits
     */
    private void validateReferences(String bookingNumber, String billOfLadingNumber) {
        // At least one reference is required
        if (bookingNumber == null && billOfLadingNumber == null) {
            throw new IllegalArgumentException(ERROR_AT_LEAST_ONE_REFERENCE_REQUIRED);
        }

        // At least one must be non-empty
        boolean hasBooking = bookingNumber != null && !bookingNumber.trim().isEmpty();
        boolean hasBol = billOfLadingNumber != null && !billOfLadingNumber.trim().isEmpty();

        if (!hasBooking && !hasBol) {
            throw new IllegalArgumentException(ERROR_AT_LEAST_ONE_REFERENCE_NON_EMPTY);
        }

        // Validate lengths
        if (hasBooking && bookingNumber.trim().length() > MAX_REFERENCE_LENGTH) {
            throw new IllegalArgumentException(String.format(ERROR_BOOKING_NUMBER_LENGTH, MAX_REFERENCE_LENGTH));
        }

        if (hasBol && billOfLadingNumber.trim().length() > MAX_REFERENCE_LENGTH) {
            throw new IllegalArgumentException(String.format(ERROR_BOL_LENGTH, MAX_REFERENCE_LENGTH));
        }
    }

    private void validateLocation(String unloc) {
        if (unloc == null || unloc.trim().isEmpty()) {
            throw new IllegalArgumentException(String.format(ERROR_INVALID_UNLOC, unloc != null ? unloc : ""));
        }

        geographyResolutionService.getGeographyByUnlocCode(unloc.trim())
                .orElseThrow(() -> new IllegalArgumentException(String.format(ERROR_INVALID_UNLOC, unloc)));
    }
}