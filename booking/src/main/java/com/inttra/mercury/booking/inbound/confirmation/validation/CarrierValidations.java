package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.inject.Singleton;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Singleton
@NoArgsConstructor
public class CarrierValidations {

    private static final MessageSupport messages = new MessageSupport("CarrierValidations");
    @Getter
    private static final String ERROR_206821 = "206821";

    public List<ValidationError> carrierBookingNumberMustExist(ConfirmPendingMessage confirmPendingMessage,
                                                               ValidationContext context) {
        if (Strings.isNullOrEmpty(confirmPendingMessage.getCarrierReferenceNumber())) {
            return Arrays.asList(ValidationError.builder(messages, ERROR_206821).build());
        }
        return Collections.emptyList();
    }
}
