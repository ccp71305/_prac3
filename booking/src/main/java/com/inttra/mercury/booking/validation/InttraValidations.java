package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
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
            BookingRequestContract request = (BookingRequestContract) contract;
            List<String> sanctionedCountries = getSanctionedCountries();
            if (!sanctionedCountries.isEmpty()) {
                List<String> countriesToEvaluate = getBookingCountries(request, context);
                log.info("Booking locations being checked for sanctions :" + String.join(",", countriesToEvaluate));
                if (sanctionedCountries.stream().anyMatch(countriesToEvaluate::contains)) {
                    return Collections.singletonList(ValidationError.builder(messages,
                            ERROR_UNAUTHORIZED_TRANSACTION).name(COMPANY_INTTRA).build());
                }
            }
        }

        return errors;
    }

    private List<String> getBookingCountries(BookingRequestContract request, ValidationContext context) {
        List<TransactionParty> bookerOrRequester =
                request.getTransactionParties().stream().filter(party -> party.calcPartyRole() == Booker || party.calcPartyRole() == Requestor).collect(Collectors.toList());
        List<String> countriesToEvaluate = new ArrayList<>();

        if (null != bookerOrRequester) {
            bookerOrRequester.stream().forEach(transactionParty -> {
                if (transactionParty.getAddress() != null && transactionParty.getAddress().getCountry() != null &&
                        transactionParty.getAddress().getCountry().getCountryCodeValue() != null) {
                    countriesToEvaluate.add(transactionParty.getAddress().getCountry().getCountryCodeValue());
                }
            });
        }

        context.getTransactionLocationAddInfoList().stream().filter(location ->
                        location.getLocationType() == LocationType.PlaceOfDelivery
                                || location.getLocationType() == LocationType.PlaceOfReceipt)
                .forEach(location -> countriesToEvaluate.add(location.getCountryIdentifierValue()));

        return countriesToEvaluate;
    }

    private List<String> getSanctionedCountries() {
        List<String> sanctionedCountries = new ArrayList<>();
        List<OptionalValidation> rules =
                optionalValidationsService.getOptionalValidations(ValidationPlanFactory.INTTRA_COMPANY_ID);

        if (!rules.isEmpty()) {
            Optional<OptionalValidation> rule =
                    rules.stream().filter(ov -> DISABLE_BOOKING_FOR_LOCATIONS.equalsIgnoreCase(ov.getRuleName())).findFirst();
            if (rule.isPresent()) {
                rule.get().getConditions().stream().forEach(condition -> {
                    if (null != condition.getValues()) {
                        condition.getValues().stream().forEach(sanctionedCountries::add);
                    }
                });
            }
        }

        return sanctionedCountries;
    }
}
