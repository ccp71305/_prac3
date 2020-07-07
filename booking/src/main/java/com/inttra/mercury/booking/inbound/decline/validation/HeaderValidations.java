package com.inttra.mercury.booking.inbound.decline.validation;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.validation.ValidationHelper;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;

import java.util.ArrayList;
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
    static final String ERROR_206009 = "206009";
    static final String ERROR_228007 = "228007";

    private static final MessageSupport messages = new MessageSupport("HeaderValidations");

    public List<ValidationError> checkForMessageDate(DeclineReplaceMessage declineReplaceMessage,
                                                     ValidationContext validationContext) {
        return validationHelper.checkForDateRange(declineReplaceMessage.getCreationDate(), messages, ERROR_206010);
    }

    public List<ValidationError> mustExistCreationDate(DeclineReplaceMessage declineReplaceMessage, ValidationContext validationContext) {
        List<ValidationError> errors = new ArrayList<>();
        if (declineReplaceMessage.getCreationDate() == null) {
            errors.add(ValidationError.builder(messages, ERROR_206009).build());
        }
        return errors;
    }

    public List<ValidationError> checkCOMForCTA(DeclineReplaceMessage declineReplaceMessage, ValidationContext validationContext) {
        if (declineReplaceMessage.getTransactionContact() != null && declineReplaceMessage.getTransactionContact().getName() != null) {
            if ((declineReplaceMessage.getTransactionContact().getEmails() != null && !declineReplaceMessage.getTransactionContact().getEmails().isEmpty()) ||
                    (declineReplaceMessage.getTransactionContact().getFaxes()  != null && !declineReplaceMessage.getTransactionContact().getFaxes().isEmpty()) ||
                    (declineReplaceMessage.getTransactionContact().getPhones() != null && !declineReplaceMessage.getTransactionContact().getPhones().isEmpty())) {
                return Collections.emptyList();
            }
        }
        List<ValidationError> errors = new ArrayList<>();
        errors.add(ValidationError.builder(messages, ERROR_228007).build());
        return errors;
    }
}