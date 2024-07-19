package com.inttra.mercury.booking.validation;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Payload;

import com.inttra.mercury.booking.model.Contract;

/**
 * Support for programmatic generation of messages triggered by JSR 303
 * annotations. Set the value of the payload attribute on the constraint
 * annotation to a class that implements this interface. 
 */
public interface MessageGenerator<T> extends Payload {

	/**
	 * Called by ValidationError::calcMessage to generate a custom
	 * message for this error.
	 */
	public String generateMessage(T contract, ValidationContext context, ConstraintViolation<?> constraintViolation);
	
}
