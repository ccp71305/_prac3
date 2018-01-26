package com.inttra.mercury.booking.validation;

import java.util.List;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.model.BookingRequestContract;

public class OptionalValidationsTest {

	@Test
	public void testContractOrTariffNumberRequired() {

		BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		
		OptionalValidations optional = new OptionalValidations();
		
		List<ValidationError> errors = optional.contractOrTariffNumberRequired(contract, context);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getKey(), "ContractOrTariffNumberRequired");
		
	}

}
