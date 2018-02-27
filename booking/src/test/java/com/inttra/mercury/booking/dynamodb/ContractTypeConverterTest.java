package com.inttra.mercury.booking.dynamodb;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.inbound.confirmation.BookingConfirmContract;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;

public class ContractTypeConverterTest {

	@Test
	public void testHandleBookingRequestContract() {
		verify(new BookingRequestContract());
	}
	
	@Test
	public void testHandleBookingConfirmContract() {
		verify(new BookingConfirmContract());
	}
	
	private void verify(Contract initial) {
		
		ContractTypeConverter converter = new ContractTypeConverter();
		
		String serialized = converter.convert(initial);
		
		Assert.assertNotNull(serialized);
		Assert.assertTrue(serialized.startsWith(initial.getClass().getName()));
		
		Contract deserialized = converter.unconvert(serialized);
		
		Assert.assertNotNull(deserialized);
		Assert.assertEquals(deserialized.getClass(), initial.getClass());
		Assert.assertEquals(deserialized, initial);
		
	}

}
