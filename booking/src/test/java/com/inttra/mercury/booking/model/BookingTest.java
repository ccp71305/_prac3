package com.inttra.mercury.booking.model;

import java.util.Set;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

public class BookingTest {

    @Test
    public void testCalcCarrier() {

        BookingDetail detail = new BookingDetail();
        detail.setCarrierId("carrierId");
        detail.setCarrierName("carrierName");
        
        Booking booking0 = new Booking(detail);

        Party carrier0 = booking0.calcCarrier();

        Assert.assertNotNull(carrier0);
        Assert.assertEquals(carrier0, new SimpleParty(PartyRole.Carrier, "carrierId", "carrierName"));
    }

    @Test
    public void testCalcCarrierCounterParties() {

        // shipper and forwarder
        BookingDetail detail0 = new BookingDetail();
        detail0.setShipperId("shipperId");
        detail0.setShipperName("shipperName");
        detail0.setForwarderId("forwarderId");
        detail0.setForwarderName("forwarderName");
        
        Booking booking0 = new Booking(detail0);

        Set<Party> counterParties0 = booking0.calcCarrierCounterParties();
        Assert.assertNotNull(counterParties0);
        Assert.assertEquals(counterParties0.size(), 2);
        Assert.assertTrue(
            counterParties0.contains(new SimpleParty(PartyRole.Shipper, "shipperId", "shipperName")));
        Assert.assertTrue(
            counterParties0.contains(
                new SimpleParty(PartyRole.Forwarder, "forwarderId", "forwarderName")));

        // shipper only
        BookingDetail detail1 = new BookingDetail();
        detail1.setShipperId("shipperId");
        detail1.setShipperName("shipperName");
        
        Booking booking1 = new Booking(detail1);

        Set<Party> counterParties1 = booking1.calcCarrierCounterParties();
        Assert.assertNotNull(counterParties1);
        Assert.assertEquals(counterParties1.size(), 1);
        Assert.assertTrue(
            counterParties1.contains(new SimpleParty(PartyRole.Shipper, "shipperId", "shipperName")));

        // forwarder only
        BookingDetail detail2 = new BookingDetail();
        detail2.setForwarderId("forwarderId");
        detail2.setForwarderName("forwarderName");
        
        Booking booking2 = new Booking(detail2);
        
        Set<Party> counterParties2 = booking2.calcCarrierCounterParties();
        Assert.assertNotNull(counterParties2);
        Assert.assertEquals(counterParties2.size(), 1);
        Assert.assertTrue(
            counterParties2.contains(
                new SimpleParty(PartyRole.Forwarder, "forwarderId", "forwarderName")));

        // no counterparties
        Booking booking3 = new Booking();
        Set<Party> counterParties3 = booking3.calcCarrierCounterParties();
        Assert.assertNotNull(counterParties3);
        Assert.assertTrue(counterParties3.isEmpty());
    }
}
