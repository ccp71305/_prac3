package com.inttra.mercury.booking.validation;

import java.io.ByteArrayOutputStream;
import java.io.ObjectOutputStream;
import java.util.List;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.model.Input;

public class ValidationPlanFactoryTest {

	@Test
	public void testJsr303() throws Exception {
		
		CarrierValidations carrierValidations = Mockito.mock(CarrierValidations.class);
		SubmitterValidations submitterValidations = Mockito.mock(SubmitterValidations.class);
		
		ValidationPlanFactory factory = new ValidationPlanFactory(carrierValidations, submitterValidations);
		
		Input input = new Input(null);
		ValidationContext context = Mockito.mock(ValidationContext.class);
		
		ValidationPlan vp = factory.newValidationPlan(input, context);
		
		List<ValidationRule> rules = vp.getRules();
		
		Assert.assertNotNull(rules);
		Assert.assertEquals(rules.size(), 1);
		
		List<ValidationError> errors = vp.apply(input, context);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
	}
	
}
