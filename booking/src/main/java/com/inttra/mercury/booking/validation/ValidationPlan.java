package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.CancelMessage;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;

public class ValidationPlan<T> {

    static final MessageSupport messages = new MessageSupport("ValidationPlan");
    static final String UNHANDLED_EXCEPTION_KEY = "unhandledException";
    private static final Logger logger = LoggerFactory.getLogger(ValidationPlan.class);
    private List<ValidationRule<T>> rules;

    public ValidationPlan(List<ValidationRule<T>> rules) {
        this.rules = rules;
    }

    public void execute (BookingRequestContract bookingRequestContract, ValidationContext context) {
        execute(bookingRequestContract,context);
    }

    public void execute (CancelMessage cancelMessage, ValidationContext context) {
        execute(cancelMessage,context);
    }

    public void execute (ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        execute(confirmPendingMessage,context);
    }

    public void execute (DeclineMessage declineMessage, ValidationContext context) {
        execute(declineMessage,context);
    }

    public void execute(Contract contract, ValidationContext context) {

        for (ValidationRule rule : rules) {
            try {
				context.addValidationRule(rule);
				List<ValidationError> errors = rule.apply(contract, context);
				errors.forEach(x -> x.calcMessage(contract, context));
                context.addAllValidationError(errors);
            } catch (Exception e) {
            	ValidationError error = ValidationError.builder(messages, UNHANDLED_EXCEPTION_KEY)
            			.exception(e)
            			.rule(rule)
            			.build();
            	error.calcMessage(contract, context);
                context.addValidationError(error);
                logger.error(e.toString(), e);
            }
        }
    }

    List<ValidationRule<T>> getRules() {
        return rules;
    }
}
