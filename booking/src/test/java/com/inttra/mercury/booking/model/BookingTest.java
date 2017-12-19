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
	public void testCalcCarrier() {
		
		Booking booking0 = new Booking();
		booking0.setCarrierId("carrierId");
		booking0.setCarrierName("carrierName");
		Party carrier0 = booking0.calcCarrier();
		Assert.assertNotNull(carrier0);
		Assert.assertEquals(carrier0, new Party(PartyRole.CARRIER, "carrierId", "carrierName"));
	}

	@Test
	@Ignore
	public void testCalcCarrierCounterParties() {

		// shipper and forwarder
		Booking booking0 = new Booking();
		booking0.setShipperId("shipperId");
		booking0.setShipperName("shipperName");
		booking0.setForwarderId("forwarderId");
		booking0.setForwarderName("forwarderName");
		Set<Party> counterParties0 = booking0.calcCarrierCounterParties();
		Assert.assertNotNull(counterParties0);
		Assert.assertEquals(counterParties0.size(), 2);
		Assert.assertTrue(counterParties0.contains(new Party(PartyRole.SHIPPER, "shipperId", "shipperName")));
		Assert.assertTrue(counterParties0.contains(new Party(PartyRole.FORWARDER, "forwarderId", "forwarderName")));
		
		// shipper only
		Booking booking1 = new Booking();
		booking1.setShipperId("shipperId");
		booking1.setShipperName("shipperName");
		Set<Party> counterParties1 = booking1.calcCarrierCounterParties();
		Assert.assertNotNull(counterParties1);
		Assert.assertEquals(counterParties1.size(), 1);
		Assert.assertTrue(counterParties1.contains(new Party(PartyRole.SHIPPER, "shipperId", "shipperName")));
		
		// forwarder only
		Booking booking2 = new Booking();
		booking2.setForwarderId("forwarderId");
		booking2.setForwarderName("forwarderName");
		Set<Party> counterParties2 = booking2.calcCarrierCounterParties();
		Assert.assertNotNull(counterParties2);
		Assert.assertEquals(counterParties2.size(), 1);
		Assert.assertTrue(counterParties2.contains(new Party(PartyRole.FORWARDER, "forwarderId", "forwarderName")));
		
		// no counterparties
		Booking booking3 = new Booking();
		Set<Party> counterParties3 = booking3.calcCarrierCounterParties();
		Assert.assertNotNull(counterParties3);
		Assert.assertTrue(counterParties3.isEmpty());
		
	}


}
