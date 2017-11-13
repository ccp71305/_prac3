package com.inttra.mercury.booking.validation;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.Input;

@Singleton
public class ValidationPlanFactory {
	
	private CarrierValidations carrierValidations;
	
	@Inject
	public ValidationPlanFactory(CarrierValidations carrierValidations) {
		this.carrierValidations = carrierValidations;
	}

	public ValidationPlan newValidationPlan(Input input, ValidationContext context) {

		List<ValidationRule> rules = new ArrayList<ValidationRule>();
		
		if (input.getAction() == BookingAction.AMEND ||	input.getAction() == BookingAction.CANCEL) {
			rules.add(carrierValidations::bookingMustExist);
		}
		
		return new ValidationPlan(rules);
		
	}
	
}
