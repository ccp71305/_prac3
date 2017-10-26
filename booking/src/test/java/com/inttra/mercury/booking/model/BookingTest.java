package com.inttra.mercury.booking.model;

import java.util.Optional;
import java.util.Set;

import org.testng.Assert;
import org.testng.annotations.Test;

public class BookingTest {

	@Test
	public void testCalcCarrierCounterParties() {

		Booking b0 = new Booking();
		b0.setShipperId(Optional.of("shipperId"));
		b0.setForwarderId(Optional.of("forwarderId"));
		Set<String> cp0 = b0.calcCarrierCounterParties();
		Assert.assertNotNull(cp0);
		Assert.assertEquals(cp0.size(), 2);
		Assert.assertTrue(cp0.contains("shipperId"));
		Assert.assertTrue(cp0.contains("forwarderId"));
		
		Booking b1 = new Booking();
		b1.setShipperId(Optional.of("shipperId"));
		Set<String> cp1 = b1.calcCarrierCounterParties();
		Assert.assertNotNull(cp1);
		Assert.assertEquals(cp1.size(), 1);
		Assert.assertTrue(cp1.contains("shipperId"));
		
		Booking b2 = new Booking();
		b2.setShipperId(Optional.of("forwarderId"));
		Set<String> cp2 = b2.calcCarrierCounterParties();
		Assert.assertNotNull(cp2);
		Assert.assertEquals(cp2.size(), 1);
		Assert.assertTrue(cp2.contains("forwarderId"));
		
		Booking b3 = new Booking();
		Set<String> cp3 = b3.calcCarrierCounterParties();
		Assert.assertNotNull(cp3);
		Assert.assertTrue(cp3.isEmpty());
		
	}

}
