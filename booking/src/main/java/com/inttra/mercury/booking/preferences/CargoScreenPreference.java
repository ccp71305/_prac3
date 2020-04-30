package com.inttra.mercury.booking.preferences;

import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;

@Slf4j
public class CargoScreenPreference {
    private static final String CARGO_SCREEN_BOOKING_ENABLED = "cargoScreenBookingEnabled";
    private OptionalValidationsService optionalValidationsService;

    @Inject
    public CargoScreenPreference(OptionalValidationsService configurationService) {
        this.optionalValidationsService = configurationService;
    }

    public boolean isCargoScreenBookingAllowed(String companyId) {
        try {
            List<OptionalValidation> companyPreferences = this.optionalValidationsService.getOptionalValidations(companyId);
            if (companyPreferences != null && companyPreferences.size() > 0) {
                return companyPreferences
                        .stream()
                        .filter(preference -> preference.getRuleName().equalsIgnoreCase(CARGO_SCREEN_BOOKING_ENABLED))
                        .findFirst()
                        .isPresent();
            }
        } catch (Exception ex) {
            log.error("Error in in Evaluating isCargoScreenBookingAllowed logic for Company Id: " + companyId, ex);
        }
        return false;
    }
}