package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.inject.Singleton;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.List;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
@NoArgsConstructor
public class HeaderValidations extends ValidationHelper{

    static final String ERROR_206010 = "206010";
    static final String ERROR_206012 = "206012";
    static final String ERROR_200100 = "200100";

    private static final MessageSupport messages = new MessageSupport("HeaderValidations");
    private static final Logger logger = LoggerFactory.getLogger(HeaderValidations.class);

    public List<ValidationError> checkForMessageDate(ConfirmPendingMessage confirmPendingMessage,
                                                                      ValidationContext validationContext) {
        return checkForDateRange(confirmPendingMessage.getMessageDate(), messages, ERROR_206010);
    }

    public List<ValidationError> checkForSIDocumentDate(ConfirmPendingMessage confirmPendingMessage,
                                                        ValidationContext validationContext) {
        return checkForDateRange(confirmPendingMessage.getSiDueDate(), messages, ERROR_206012);
    }

    private List<ValidationError> checkForVGMCutOffDate(ConfirmPendingMessage confirmPendingMessage,
                                                        ValidationContext validationContext) {
        return checkForDateRange(confirmPendingMessage.getSiDueDate(), messages, ERROR_200100);
    }




}
