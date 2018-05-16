package com.inttra.mercury.booking.inbound.decline.validation;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.inbound.confirmation.validation.ValidationHelper;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.List;

@Singleton
public class HeaderValidations {
    private ValidationHelper validationHelper;

    @Inject
    public HeaderValidations(ValidationHelper validationHelper) {
        this.validationHelper = validationHelper;
    }

    static final String ERROR_206010 = "206010";

    private static final MessageSupport messages = new MessageSupport("HeaderValidations");

    public List<ValidationError> checkForMessageDate(DeclineMessage declineMessage,
                                                     ValidationContext validationContext) {
        return validationHelper.checkForDateRange(declineMessage.getCreationDate(), messages, ERROR_206010);
    }
}
