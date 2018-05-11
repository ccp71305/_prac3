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

    private static final MessageSupport messages = new MessageSupport("HeaderValidations");
    private static final Logger logger = LoggerFactory.getLogger(HeaderValidations.class);

    public List<ValidationError> checkForConfirmationResponseTypeCode(ConfirmPendingMessage confirmPendingMessage,
                                                                      ValidationContext validationContext) {

    }
}
