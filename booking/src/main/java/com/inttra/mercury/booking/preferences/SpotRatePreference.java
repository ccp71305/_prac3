package com.inttra.mercury.booking.preferences;

import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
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
public class SpotRatePreference {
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
            boolean bookerCondition = false;
            boolean bookerCountryCondition = false;
            List<OptionalValidation> carrierPreferences = this.optionalValidationsService.getOptionalValidations(carrierId);
            if (carrierPreferences != null && carrierPreferences.size() > 0) {
                Optional<OptionalValidation> isSpotRateAllowed = carrierPreferences
                        .stream()
                        .filter(preference -> preference.getRuleName().equalsIgnoreCase(SPOT_RATE_BOOKING_ALLOWED))
                        .findFirst();

                if (isSpotRateAllowed.isPresent()) {
                    Optional<Condition> bookerIdCondition = getConditions(isSpotRateAllowed.get(), TargetType.BOOKER, ValueType.INTTRA_COMPANY_ID);
                    Optional<Condition> bookerIdCountryCondition = getConditions(isSpotRateAllowed.get(), TargetType.BOOKERS_LOCATION, ValueType.COUNTRY_CODE);

                    if (bookerIdCondition.isPresent() && bookerIdCondition.get().getValues().contains(bookerId)) {
                        bookerCondition = true;
                    }

                    if (bookerIdCountryCondition.isPresent()) {
                        bookerCountryCondition = evaluateBookerIdCountryCondition(bookerIdCountryCondition.get(), bookerId);
                    }
                }
            }
            return bookerCondition || bookerCountryCondition;
        } catch (Exception ex) {
            log.error("Error in in Evaluating isSpotRateBookingAllowed logic for Carrier Id: " + carrierId + "\n Booker Id: " + bookerId, ex);
        }
        return false;
    }

    private Optional<Condition> getConditions(OptionalValidation validation, TargetType targetType, ValueType valueType) {
        return validation.getConditions()
                .stream()
                .filter(condition -> condition.getTargetType().equals(targetType)
                        && condition.getValueType().equals(valueType))
                .findAny();
    }

    private boolean evaluateBookerIdCountryCondition(Condition bookerIdCountryCondition, String bookerId) {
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
                    Optional<Geography> bookerLocation = this.geographyService.getGeographyById(Integer.valueOf(geoLocationId));
                    return bookerLocation.isPresent() && bookerIdCountryCondition.getValues().contains(bookerLocation.get().getCountryCode());
                }

            }
        }
        return false;
    }
}
