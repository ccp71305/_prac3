package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Requestor;

@Singleton
@Slf4j
public class InttraValidations {

    public static final String DISABLE_BOOKING_FOR_LOCATIONS = "disableBookingForLocations";
    public static final String COMPANY_INTTRA = "INTTRA";
    static final String ERROR_UNAUTHORIZED_TRANSACTION = "UNAUTHORIZED_TRANSACTION";
    private static final MessageSupport messages = new MessageSupport("InttraValidations");
    private final OptionalValidationsService optionalValidationsService;


    @Inject
    public InttraValidations(OptionalValidationsService configurationService) {
        this.optionalValidationsService = configurationService;
    }

    public List<ValidationError> isBookingFromOrToSanctionedCountry(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        if (contract instanceof BookingRequestContract) {
            List<OptionalValidation> rules =
                    optionalValidationsService.getOptionalValidations(ValidationPlanFactory.INTTRA_COMPANY_ID);
            if (null != rules && !rules.isEmpty()) {
                Optional<OptionalValidation> rule =
                        rules.stream().filter(ov -> DISABLE_BOOKING_FOR_LOCATIONS.equalsIgnoreCase(ov.getRuleName())).findFirst();
                if (rule.isPresent() && null != rule.get().getConditions() && !rule.get().getConditions().isEmpty()) {
                    if (isBookerOrRequesterLocationSanctioned(context, rule) ||
                            (!(isAllowedUNLOC(context,rule,TargetType.PLACE_OF_DELIVERY)
                            || isAllowedUNLOC(context,rule,TargetType.PLACE_OF_RECEIPT))// this is a unloc thats not from a sanctioned country/allowed un loc code from a sanctioned country
                            && (isDisallowedCountryCode(context,rule, TargetType.PLACE_OF_RECEIPT)
                            || isDisallowedCountryCode(context,rule, TargetType.PLACE_OF_DELIVERY)))) {
                        return Collections.singletonList(ValidationError.builder(messages,
                                ERROR_UNAUTHORIZED_TRANSACTION).name(COMPANY_INTTRA).build());
                    }
                }
            }
        }

        return errors;
    }

    private boolean isBookerOrRequesterLocationSanctioned(ValidationContext context,
                                                          Optional<OptionalValidation> rule) {
        List<String> sanctionedBookerSubmitterLocations = new ArrayList<>();
        rule.get().getConditions().stream().filter(condition -> TargetType.BOOKERS_LOCATION ==
                condition.getTargetType() || TargetType.SUBMITTER_LOCATION ==
                condition.getTargetType()).forEach(condition -> {
            if (null != condition.getValues()) {
                sanctionedBookerSubmitterLocations.addAll(condition.getValues());
            }
        });

        if (!sanctionedBookerSubmitterLocations.isEmpty()) {
            List<String> bookerRequesterCountries = getBookerRequesterCountries(context);
            if (sanctionedBookerSubmitterLocations.stream().anyMatch(bookerRequesterCountries::contains)) {
                log.info("Booking Rejected Carrier Id:{} Carrier Name:{} Channel:{} Booker Id:{} Booker Name:{} Booker Country:{}",
                        context.getCarrier().getPartyId(), context.getCarrier().getPartyName(), context.getChannel(),
                        context.getBooker().getPartyId(),
                        context.getBooker().getPartyName(),
                        bookerRequesterCountries);
                return true;
            }
        }
        return false;
    }

    private boolean isDisallowedCountryCode(ValidationContext context, Optional<OptionalValidation> rule,TargetType targetType) {
        Set<String> sanctionedCountryCode = rule.get().getConditions().stream()
                .filter(condition -> targetType ==
                        condition.getTargetType() && ValueType.COUNTRY_CODE == condition.getValueType())
                .flatMap(condition -> condition.getValues().stream())
                .collect(Collectors.toSet());

        LocationType locType = LocationType.PlaceOfReceipt;
        if (targetType == TargetType.PLACE_OF_DELIVERY){
            locType = LocationType.PlaceOfDelivery;
        }

       if (!sanctionedCountryCode.isEmpty()) {
            String locCountryCode = getLocCountryCode(context,locType);
            if (sanctionedCountryCode.stream().
                    anyMatch(locCountryCode::equalsIgnoreCase)) {
                return true;
            }
        }


        return false;
    }

    private boolean isAllowedUNLOC(ValidationContext context, Optional<OptionalValidation> rule,TargetType targetType) {
        Set<String> sanctionedUNLOC = rule.get().getConditions().stream()
                .filter(condition -> targetType ==
                        condition.getTargetType() && ValueType.UNLOC == condition.getValueType())
                .flatMap(condition -> condition.getValues().stream())
                .collect(Collectors.toSet());

        LocationType locType = LocationType.PlaceOfReceipt;
        if (targetType == TargetType.PLACE_OF_DELIVERY) {
            locType = LocationType.PlaceOfDelivery;
        }

        if (!sanctionedUNLOC.isEmpty()) {
            String locUnloc = getLocUNLOC(context, locType);
            if (sanctionedUNLOC.stream().
                    anyMatch(locUnloc::equalsIgnoreCase)) {
                return true; //allow booking from these countries
            }

        }
        return false;
    }



    private List<String> getBookerRequesterCountries(ValidationContext context) {
        List<TransactionParty> bookerOrRequester =
                context.getResolvedParties().values().stream().filter(party -> party.calcPartyRole() == Booker || party.calcPartyRole() == Requestor).collect(Collectors.toList());
        List<String> countriesToEvaluate = new ArrayList<>();

        if (null != bookerOrRequester) {
            bookerOrRequester.stream().forEach(transactionParty -> {
                if (transactionParty.getAddress() != null && transactionParty.getAddress().getCountry() != null &&
                        transactionParty.getAddress().getCountry().getCountryCodeValue() != null) {
                    countriesToEvaluate.add(transactionParty.getAddress().getCountry().getCountryCodeValue());
                }
            });
        }
        return countriesToEvaluate;
    }

    private String getLocCountryCode(ValidationContext context,LocationType locationType) {
        String locCode = "";
        Optional<LocationAdditionalInfo> loc = context.getTransactionLocationAddInfoList().stream().filter(location ->
                location.getLocationType() == locationType).findFirst();
        if (loc.isPresent() && loc.get().getCountryIdentifierValue() != null) {
            locCode = loc.get().getCountryIdentifierValue();
        }
        return locCode;
    }

    private String getLocUNLOC(ValidationContext context,LocationType locationType) {
        String locCode = "";
        Optional<LocationAdditionalInfo> loc = context.getTransactionLocationAddInfoList().stream().filter(location ->
                location.getLocationType() == locationType).findFirst();
        if (loc.isPresent() && loc.get().getGeography()!= null
                && StringUtils.isNotBlank(loc.get().getGeography().getUnLocode())) {
            locCode = loc.get().getGeography().getUnLocode();
        }
        return locCode;
    }


}
