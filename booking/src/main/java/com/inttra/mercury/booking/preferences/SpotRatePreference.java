package com.inttra.mercury.booking.preferences;

import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;

import javax.inject.Inject;
import java.util.List;
import java.util.Optional;

public class SpotRatePreference {
    private static final String SPOT_RATE_BOOKING_ALLOWED = "spotRateBookingAllowed";
    private OptionalValidationsService optionalValidationsService;

    @Inject
    public SpotRatePreference(OptionalValidationsService configurationService) {
        this.optionalValidationsService = configurationService;
    }

    public boolean spotRateBookingAllowedForBooker(String carrierId, String bookerId) {
        List<OptionalValidation> carrierPreferences = this.optionalValidationsService.getOptionalValidations(carrierId);
        if (carrierPreferences != null && carrierPreferences.size() > 0) {
            Optional<OptionalValidation> isSpotRateAllowed = carrierPreferences
                    .stream()
                    .filter(preference -> preference.getRuleName().equalsIgnoreCase(SPOT_RATE_BOOKING_ALLOWED))
                    .findFirst();

            if (isSpotRateAllowed.isPresent()) {
                return isSpotRateAllowed.get()
                        .getConditions()
                        .stream()
                        .anyMatch(condition -> condition.getValues().contains(bookerId));
            }

        }
        return false;
    }
}
