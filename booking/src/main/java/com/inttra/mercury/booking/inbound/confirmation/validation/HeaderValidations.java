package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationHelper;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Singleton
public class HeaderValidations {

    private ValidationHelper validationHelper;

    @Inject
    public HeaderValidations(ValidationHelper validationHelper) {
        this.validationHelper = validationHelper;
    }

    static final String ERROR_206010 = "206010";
    static final String ERROR_206012 = "206012";
    static final String ERROR_200100 = "200100";
    static final String ERROR_224018 = "224018";
    static final String ERROR_206009 = "206009";
    static final String ERROR_228007 = "228007";

    private static final MessageSupport messages = new MessageSupport("HeaderValidations");

    public List<ValidationError> checkForMessageDate(ConfirmPendingMessage confirmPendingMessage,
                                                     ValidationContext validationContext) {
        return validationHelper.checkForDateRange(confirmPendingMessage.getCreationDate(), messages, ERROR_206010);
    }

    public List<ValidationError> mustExistCreationDate(ConfirmPendingMessage confirmPendingMessage, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        if (confirmPendingMessage.getCreationDate() == null) {
            errors.add(ValidationError.builder(messages, ERROR_206009).build());
        }
        return errors;
    }

    public List<ValidationError> checkForSIDocumentDate(ConfirmPendingMessage confirmPendingMessage,
                                                        ValidationContext validationContext) {
        return validationHelper.checkForDateRange(confirmPendingMessage.getSiDueDate(), messages, ERROR_206012);
    }

    public List<ValidationError> checkForVGMCutOffDate(ConfirmPendingMessage confirmPendingMessage,
                                                       ValidationContext validationContext) {
        return validationHelper.checkForDateRange(confirmPendingMessage.getVgmDueDate(), messages, ERROR_200100);
    }

    public List<ValidationError> checkResponseType(ConfirmPendingMessage confirmPendingMessage,
                                                   ValidationContext validationContext) {
        if (confirmPendingMessage.getBookingState().equals(BookingState.CONFIRM)
                && confirmPendingMessage.getBookingResponseType() == null) {
            return Arrays.asList(ValidationError.builder(messages, ERROR_224018).identifierValue(confirmPendingMessage.getBookingState().name()).build());
        }
        return Collections.emptyList();
    }

    public List<ValidationError> checkCOMForCTA(ConfirmPendingMessage confirmPendingMessage,
                                                ValidationContext validationContext) {
        if (confirmPendingMessage.getTransactionContact() != null && confirmPendingMessage.getTransactionContact().getName() != null) {
            if ((confirmPendingMessage.getTransactionContact().getEmails() != null && !confirmPendingMessage.getTransactionContact().getEmails().isEmpty()) ||
                    (confirmPendingMessage.getTransactionContact().getFaxes()  != null && !confirmPendingMessage.getTransactionContact().getFaxes().isEmpty()) ||
                    (confirmPendingMessage.getTransactionContact().getPhones() != null && !confirmPendingMessage.getTransactionContact().getPhones().isEmpty())) {
                return Collections.emptyList();
            }
        }
        List<ValidationError> errors = new ArrayList<>();
        errors.add(ValidationError.builder(messages, ERROR_228007).build());
        return errors;
    }
}