package com.inttra.mercury.booking.validation;

import java.util.List;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.util.CollectionSupport;

public class OptionalValidationsTest {

	@Test
	public void testContractOrTariffNumberRequired() {

		BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		
		OptionalValidations optional = new OptionalValidations();
		
		List<ValidationError> errors = optional.contractOrTariffNumberRequired(contract, context);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), "ContractOrTariffNumberRequired");
		
	}
	
	@Test
	public void testContractOrTariffNumberRequiredMissingReferenceValue() {

		BRReference ref = new BRReference();
		ref.setReferenceType(BRReferenceType.ContractNumber);
		
		BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
		Mockito.when(contract.getReferences()).thenReturn(CollectionSupport.list(ref));
		
		ValidationContext context = Mockito.mock(ValidationContext.class);
		
		OptionalValidations optional = new OptionalValidations();
		
		List<ValidationError> errors = optional.contractOrTariffNumberRequired(contract, context);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 1);
		Assert.assertEquals(errors.get(0).getCode(), "ContractOrTariffNumberRequired");

	}
	
	@Test
	public void testContractOrTariffNumberRequiredBothPresent() {
		
		BRReference ref1 = new BRReference();
		ref1.setReferenceType(BRReferenceType.ContractNumber);
		ref1.setReferenceValue(TestSupport.genRandomString("CONTRACT_NUMBER_"));

		BRReference ref2 = new BRReference();
		ref2.setReferenceType(BRReferenceType.FreightTariffNumber);
		ref2.setReferenceValue(TestSupport.genRandomString("FREIGHT_TARIFF_NUMBER_"));
		
		BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
		Mockito.when(contract.getReferences()).thenReturn(CollectionSupport.list(ref1, ref2));

		ValidationContext context = Mockito.mock(ValidationContext.class);
		
		OptionalValidations optional = new OptionalValidations();
		
		List<ValidationError> errors = optional.contractOrTariffNumberRequired(contract, context);
		
		Assert.assertNotNull(errors);
		Assert.assertEquals(errors.size(), 0);


	}
	
}
