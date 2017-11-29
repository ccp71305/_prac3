package com.inttra.mercury.booking.validation;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.util.MessageSupport;

public class ValidationPlan {
	
	private static final Logger logger = LoggerFactory.getLogger(ValidationPlan.class);
	
	static final MessageSupport messages = new MessageSupport("ValidationPlan");
	
	static final String UNHANDLED_EXCEPTION_KEY = "unhandledException";
	
	private List<ValidationRule> rules;
	
	public ValidationPlan(List<ValidationRule> rules) {
		this.rules = rules;
	}
	
	public List<ValidationError> apply(Input input, ValidationContext context) {
		
		List<ValidationError> errors = new ArrayList<ValidationError>();

		for (ValidationRule rule : rules) {
			try {
				errors.addAll(rule.apply(input, context));
			}
			catch (Exception e) {
				errors.add(new ValidationError(UNHANDLED_EXCEPTION_KEY, messages.resolveMessage(UNHANDLED_EXCEPTION_KEY, 
								MessageSupport.newELContext("exception", e, "rule", rule, "input", input, "context", context))));
				logger.error(e.toString(), e);
			}
		}
		
		return errors;
		
	}

	List<ValidationRule> getRules() { 
		return rules;
	}
	
}
