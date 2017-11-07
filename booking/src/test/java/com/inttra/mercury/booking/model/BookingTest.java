package com.inttra.mercury.booking.model;

import java.util.Optional;
import java.util.Set;

import org.testng.Assert;
import org.testng.annotations.Test;

public class BookingTest {

	@Test
	public void testCalcCarrierCounterParties() {

		// shipper and forwarder
		Booking booking0 = new Booking();
		booking0.setShipperId(Optional.of("shipperId"));
		booking0.setForwarderId(Optional.of("forwarderId"));
		Set<String> counterParties0 = booking0.calcCarrierCounterParties();
		Assert.assertNotNull(counterParties0);
		Assert.assertEquals(counterParties0.size(), 2);
		Assert.assertTrue(counterParties0.contains("shipperId"));
		Assert.assertTrue(counterParties0.contains("forwarderId"));
		
		// shipper only
		Booking booking1 = new Booking();
		booking1.setShipperId(Optional.of("shipperId"));
		Set<String> counterParties1 = booking1.calcCarrierCounterParties();
		Assert.assertNotNull(counterParties1);
		Assert.assertEquals(counterParties1.size(), 1);
		Assert.assertTrue(counterParties1.contains("shipperId"));
		
		// forwarder only
		Booking booking2 = new Booking();
		booking2.setShipperId(Optional.of("forwarderId"));
		Set<String> counterParties2 = booking2.calcCarrierCounterParties();
		Assert.assertNotNull(counterParties2);
		Assert.assertEquals(counterParties2.size(), 1);
		Assert.assertTrue(counterParties2.contains("forwarderId"));
		
		// no counterparties
		Booking booking3 = new Booking();
		Set<String> counterParties3 = booking3.calcCarrierCounterParties();
		Assert.assertNotNull(counterParties3);
		Assert.assertTrue(counterParties3.isEmpty());
		
	}

}
