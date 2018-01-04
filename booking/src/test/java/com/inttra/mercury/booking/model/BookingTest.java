package com.inttra.mercury.booking.model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.sun.org.apache.xml.internal.serialize.OutputFormat;
import com.sun.org.apache.xml.internal.serialize.XMLSerializer;
import org.junit.Ignore;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.w3c.dom.Document;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.SchemaOutputResolver;
import javax.xml.transform.Result;
import javax.xml.transform.dom.DOMResult;

public class BookingTest {

	@Test
	@Ignore
	public void testCalcCarrierCounterParties() {

		// shipper and forwarder
		Booking booking0 = new Booking();
		booking0.setShipperId("shipperId");
		booking0.setForwarderId("forwarderId");
		Set<String> counterParties0 = booking0.calcCarrierCounterParties();
		Assert.assertNotNull(counterParties0);
		Assert.assertEquals(counterParties0.size(), 2);
		Assert.assertTrue(counterParties0.contains("shipperId"));
		Assert.assertTrue(counterParties0.contains("forwarderId"));
		
		// shipper only
		Booking booking1 = new Booking();
		booking1.setShipperId("shipperId");
		Set<String> counterParties1 = booking1.calcCarrierCounterParties();
		Assert.assertNotNull(counterParties1);
		Assert.assertEquals(counterParties1.size(), 1);
		Assert.assertTrue(counterParties1.contains("shipperId"));
		
		// forwarder only
		Booking booking2 = new Booking();
		booking2.setShipperId("forwarderId");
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
