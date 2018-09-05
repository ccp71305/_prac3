package com.inttra.mercury.booking.inbound.decline.validation;

import com.google.common.base.Strings;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.ArrayList;
import java.util.List;
import lombok.NoArgsConstructor;

@Singleton
@NoArgsConstructor
public class CommentValidations {

    private static final MessageSupport messages = new MessageSupport("CarrierValidations");

    public final static String ERROR_206800 = "206800";

    public List<ValidationError> carrierCommentsMustExist(DeclineReplaceMessage declineReplaceMessage, ValidationContext context) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        if(declineReplaceMessage.getGeneralComments() == null ||
            (declineReplaceMessage.getGeneralComments() != null && declineReplaceMessage.getGeneralComments().isEmpty()) ||
            (declineReplaceMessage.getGeneralComments() != null && !declineReplaceMessage.getGeneralComments().stream().anyMatch(comment -> !Strings.isNullOrEmpty(comment)))) {
            validationErrorList.add(ValidationError.builder(messages, ERROR_206800).build());
        }
        return validationErrorList;
    }
}
