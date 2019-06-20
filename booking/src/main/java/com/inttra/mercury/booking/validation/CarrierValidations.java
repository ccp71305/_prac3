package com.inttra.mercury.booking.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.util.MessageSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import static com.inttra.mercury.booking.validation.OptionalValidations.SMBN_RULENAME;

@Singleton
public class CarrierValidations {

    private OptionalValidationsService optionalValidationsService;

    @Inject
    public CarrierValidations(OptionalValidationsService configurationService) {
        this.optionalValidationsService = configurationService;
    }

    static final String ERROR_200118 = "200118";
    static final String ERROR_200068 = "200068";

    private static final MessageSupport messages = new MessageSupport("CarrierValidations");

    public List<ValidationError> bookingMustExist(
        Contract contract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<ValidationError>();
        if (validationContext.getBooking() == null) {
            if (contract.getCarrierReferenceNumber() != null) {
                errors.add(ValidationError.builder(messages, "CV-1").build());
            } else if (contract.getInttraReference() != null) {
                errors.add(ValidationError.builder(messages, "CV-2").build());
            }
        }
        return errors;
    }

    public List<ValidationError> bookingMustNotExist(
        Contract contract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<ValidationError>();
        if (validationContext.getBooking() != null) {
            errors.add(ValidationError.builder(messages, "CV-2").build());
        }
        return errors;
    }

    public List<ValidationError> matchCarrierOnRecord(Contract contract, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        boolean calcCarrierMatch = false;
        boolean origCarrierMatch = false;
        TransactionParty resolvedCarrier = validationContext.getResolvedParties().get(PartyRole.Carrier);
        if (resolvedCarrier.getPartyINTTRACompanyId().equals(validationContext.getBooking().calcCarrier().getPartyINTTRACompanyId())) {
            calcCarrierMatch = true;
        }

        if (resolvedCarrier.getPartyINTTRACompanyId().equals(validationContext.getBooking().getDetails().get(0).getCarrierId())) {
            origCarrierMatch = true;
        }

        if (!(origCarrierMatch || calcCarrierMatch)) {
            errors.add(ValidationError.builder(messages, ERROR_200118)
                    .name(resolvedCarrier.getPartyName())
                    .invalidFieldName(validationContext.getBooking().calcCarrier().getPartyName())
                    .build());
        }

        return errors;
    }

    public List<ValidationError> doesCarrierAllowSMBN(BookingRequestContract contract, ValidationContext context) {
        String bookingNumberReference = contract.calcTransactionReferences().stream()
            .filter(Objects::nonNull).filter(reference -> BRReferenceType.BookingNumber.toString().equalsIgnoreCase(reference.calcReferenceType()))
            .map(TransactionReference::getReferenceValue).findFirst().orElse("");
        if(!Strings.isNullOrEmpty(bookingNumberReference)) {
            Set<String> rulesList =  optionalValidationsService.listOptionalValidations(context.getCarrier().getPartyId());
            if(!rulesList.contains(SMBN_RULENAME)) {
                return Collections.singletonList(ValidationError.builder(messages, ERROR_200068)
                    .name(context.getCarrier().getPartyName()).build());
            }
        }
        return Collections.emptyList();
    }

}
