package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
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
            List<OptionalValidation> rules =
                    optionalValidationsService.getOptionalValidations(ValidationPlanFactory.INTTRA_COMPANY_ID);
            if (null != rules && !rules.isEmpty()) {
                Optional<OptionalValidation> rule =
                        rules.stream().filter(ov -> DISABLE_BOOKING_FOR_LOCATIONS.equalsIgnoreCase(ov.getRuleName())).findFirst();
                if (rule.isPresent() && null != rule.get().getConditions() && !rule.get().getConditions().isEmpty()) {
                    if (isBookerOrRequesterLocationSanctioned(context, rule) || isPlaceOfReceiptSanctioned(context,
                            rule) || isPlaceOfDeliverySanctioned(context, rule)) {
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

    private boolean isPlaceOfReceiptSanctioned(ValidationContext context, Optional<OptionalValidation> rule) {
        List<String> sanctionedPlaceOfReceipts = new ArrayList<>();
        rule.get().getConditions().stream().filter(condition -> TargetType.PLACE_OF_RECEIPT ==
                condition.getTargetType()).forEach(condition -> {
            if (null != condition.getValues()) {
                sanctionedPlaceOfReceipts.addAll(condition.getValues());
            }
        });

        if (!sanctionedPlaceOfReceipts.isEmpty()) {
            String plor = getBookingPlaceOfReceipt(context);
            if (sanctionedPlaceOfReceipts.stream().anyMatch(plor::equalsIgnoreCase)) {
                log.info("Booking Rejected Carrier Id:{} Carrier Name:{} Channel:{} Booker Id:{} Booker Name:{} " +
                                "PLOR:{} Container Count:{}",
                        context.getCarrier().getPartyId(), context.getCarrier().getPartyName(), context.getChannel(), context.getBooker().getPartyId(), context.getBooker().getPartyName(), plor);
                return true;
            }
        }
        return false;
    }

    private boolean isPlaceOfDeliverySanctioned(ValidationContext context, Optional<OptionalValidation> rule) {
        String bookingPlaceOfDelivery = getBookingPlaceOfDelivery(context);
        List<String> sanctionedPlaceOfDeliveries = new ArrayList<>();
        rule.get().getConditions().stream().filter(condition -> TargetType.PLACE_OF_DELIVERY ==
                condition.getTargetType()).forEach(condition -> {
            if (null != condition.getValues()) {
                sanctionedPlaceOfDeliveries.addAll(condition.getValues());
            }
        });
        if (!sanctionedPlaceOfDeliveries.isEmpty()) {
            String plod = bookingPlaceOfDelivery;
            if (sanctionedPlaceOfDeliveries.stream().anyMatch(plod::equalsIgnoreCase)) {
                log.info("Booking Rejected Carrier Id:{} Carrier Name:{} Channel:{} Booker Id:{} Booker Name:{} PLOD:{}",
                        context.getCarrier().getPartyId(), context.getCarrier().getPartyName(), context.getChannel(),
                        context.getBooker().getPartyId(), context.getBooker().getPartyName(), plod);
                return true;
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

    private String getBookingPlaceOfReceipt(ValidationContext context) {
        String plorCode = "";
        Optional<LocationAdditionalInfo> plor = context.getTransactionLocationAddInfoList().stream().filter(location ->
                location.getLocationType() == LocationType.PlaceOfReceipt).findFirst();
        if (plor.isPresent() && plor.get().getCountryIdentifierValue() != null) {
            plorCode = plor.get().getCountryIdentifierValue();
        }
        return plorCode;
    }

    private String getBookingPlaceOfDelivery(ValidationContext context) {

        String plodCode = "";
        Optional<LocationAdditionalInfo> plod = context.getTransactionLocationAddInfoList().stream().filter(location ->
                location.getLocationType() == LocationType.PlaceOfDelivery).findFirst();
        if (plod.isPresent() && plod.get().getCountryIdentifierValue() != null) {
            plodCode = plod.get().getCountryIdentifierValue();
        }
        return plodCode;
    }
}
