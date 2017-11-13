package com.inttra.mercury.booking.validation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.el.ELContext;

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
				errors.add(new ValidationError(UNHANDLED_EXCEPTION_KEY, messages.resolveMessage(UNHANDLED_EXCEPTION_KEY, newELContext(e, rule, input, context))));
				logger.error(e.toString(), e);
			}
		}
		
		return errors;
		
	}
	
	private ELContext newELContext(Exception e, ValidationRule rule, Input input, ValidationContext context) {
		Map<String, Object> root = new HashMap<String, Object>();
		root.put("exception", e);
		root.put("rule", rule);
		root.put("input", input);
		root.put("context", context);
		return MessageSupport.newELContext(root);
	}
	

	
}
