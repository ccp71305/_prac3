package com.inttra.mercury.booking.preferences;

import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.participant.model.Address;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
public class SpotRatePreference extends Condition {
    private static final String SPOT_RATE_BOOKING_ALLOWED = "spotRateBookingAllowed";
    private OptionalValidationsService optionalValidationsService;
    private NetworkParticipantService networkParticipantService;
    private GeographyService geographyService;

    @Inject
    public SpotRatePreference(OptionalValidationsService configurationService,
                              NetworkParticipantService networkParticipantService,
                              GeographyService geographyService) {
        this.optionalValidationsService = configurationService;
        this.networkParticipantService = networkParticipantService;
        this.geographyService = geographyService;
    }

    public boolean isSpotRateBookingAllowed(String carrierId, String bookerId) {
        try {
            List<OptionalValidation> carrierPreferences = this.optionalValidationsService.getOptionalValidations(carrierId);
            if (carrierPreferences != null && carrierPreferences.size() > 0) {
                Optional<OptionalValidation> isSpotRateAllowed = carrierPreferences
                        .stream()
                        .filter(preference -> preference.getRuleName().equalsIgnoreCase(SPOT_RATE_BOOKING_ALLOWED))
                        .findFirst();

                if (isSpotRateAllowed.isPresent()) {
                    String bookerCountryCode = getBookerCountryCode(bookerId);
                    PreferenceEvaluator preferenceEvaluator = PreferenceEvaluator.builder()
                            .bookerInttraCompanyId(bookerId)
                            .bookerCountryCode(bookerCountryCode)
                            .build();
                    return preferenceEvaluator.evaluateConditions(isSpotRateAllowed.get().getConditions(), isSpotRateAllowed.get().getConditionOperator());
                }
            }
        } catch (Exception ex) {
            log.error("Error in in Evaluating isSpotRateBookingAllowed logic for Carrier Id: " + carrierId + "\n Booker Id: " + bookerId, ex);
        }
        return false;
    }

    private String getBookerCountryCode(String bookerId) {
        Optional<NetworkParticipant> booker = this.networkParticipantService.getByInttraCompanyId(bookerId);
        if (booker.isPresent()) {
            List<Address> addresses = booker.get().getAddress();
            if (addresses != null) {
                String geoLocationId = addresses.stream()
                        .map(Address::getGeoLocationId)
                        .filter(Objects::nonNull)
                        .findFirst()
                        .orElse(null);
                if (geoLocationId != null) {
                    try {
                        return this.geographyService.getGeographyById(Integer.valueOf(geoLocationId)).map(Geography::getCountryCode).orElse(null);
                    } catch (NumberFormatException ex) {
                        log.error(geoLocationId + " is not a proper geolocation ID");
                    }
                }
            }
        }
        return null;
    }
}
