package com.inttra.mercury.visibility.inbound.validator;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.networkservices.participant.ParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.inbound.exception.CargoVisibilityPermissionException;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Optional;

/**
 * Validator for cargo visibility requests
 */
@Slf4j
public class CargoVisibilityValidator {

    private static final String COMPONENT_CARGO_VISIBILITY_API = "cargo-visibility-api";
    private static final int MAX_REFERENCE_LENGTH = 35;

    private final ParticipantService participantService;
    private final EventLogHandler eventLogHandler;

    @Inject
    public CargoVisibilityValidator(ParticipantService participantService,
                                    EventLogHandler eventLogHandler) {
        this.participantService = participantService;
        this.eventLogHandler = eventLogHandler;
    }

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
    }

    /**
     * Validate carrier SCAC and return carrier info
     */
    public NetworkParticipant validateAndGetCarrier(String carrierScac) {
        Optional<NetworkParticipant> networkParticipant = participantService.getByScacCode(carrierScac.trim());
        if (networkParticipant.isEmpty()) {
            throw new IllegalArgumentException("Invalid carrier SCAC: " + carrierScac);
        }
        return networkParticipant.get();
    }

    /**
     * Validate carrier SCAC is provided
     */
    private void validateCarrierScac(String carrierScac) {
        if (carrierScac == null || carrierScac.trim().isEmpty()) {
            throw new IllegalArgumentException("carrierSCAC is required");
        }
    }

    /**
     * Validate that at least one reference is provided and within length limits
     */
    private void validateReferences(String bookingNumber, String billOfLadingNumber) {
        // At least one reference is required
        if (bookingNumber == null && billOfLadingNumber == null) {
            throw new IllegalArgumentException("At least one of bookingNumber or billOfLadingNumber is required");
        }

        // At least one must be non-empty
        boolean hasBooking = bookingNumber != null && !bookingNumber.trim().isEmpty();
        boolean hasBol = billOfLadingNumber != null && !billOfLadingNumber.trim().isEmpty();

        if (!hasBooking && !hasBol) {
            throw new IllegalArgumentException("At least one of bookingNumber or billOfLadingNumber must be non-empty");
        }

        // Validate lengths
        if (hasBooking && bookingNumber.trim().length() > MAX_REFERENCE_LENGTH) {
            throw new IllegalArgumentException("BookingNumber must not be greater than " + MAX_REFERENCE_LENGTH + " characters");
        }

        if (hasBol && billOfLadingNumber.trim().length() > MAX_REFERENCE_LENGTH) {
            throw new IllegalArgumentException("BillOfLadingNumber must not be greater than " + MAX_REFERENCE_LENGTH + " characters");
        }
    }
}