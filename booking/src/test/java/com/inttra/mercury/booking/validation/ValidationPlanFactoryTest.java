package com.inttra.mercury.booking.validation;

import java.util.List;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ValidationPlanFactoryTest {

	@Test
	public void testJsr303() throws Exception {
		
		CarrierValidations carrierValidations = Mockito.mock(CarrierValidations.class);
		BookerValidations bookerValidations = Mockito.mock(BookerValidations.class);
		
		ValidationPlanFactory factory = new ValidationPlanFactory(carrierValidations, bookerValidations);

		BookingRequestContract input = new BookingRequestContract();
		input.setBookingState(BookingRequestStateType.BookingRequest);
		ValidationContext context = Mockito.mock(ValidationContext.class);
		
		ValidationPlan vp = factory.newValidationPlan(input, context);
		
		List<ValidationRule> rules = vp.getRules();
		
		Assert.assertNotNull(rules);
		Assert.assertEquals(rules.size(), 3);
		
		List<ValidationError> errors = vp.apply(input, context);
		
		//Assert.assertNotNull(errors);
		//Assert.assertTrue(errors.size() > 0);
	}
	
}
