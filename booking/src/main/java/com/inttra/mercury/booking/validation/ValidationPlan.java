package com.inttra.mercury.booking.validation;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;

public class ValidationPlan {

    static final MessageSupport messages = new MessageSupport("ValidationPlan");
    static final String UNHANDLED_EXCEPTION_KEY = "unhandledException";
    private static final Logger logger = LoggerFactory.getLogger(ValidationPlan.class);
    private List<ValidationRule> rules;

    public ValidationPlan(List<ValidationRule> rules) {
        this.rules = rules;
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

    List<ValidationRule> getRules() {
        return rules;
    }
}
