package com.inttra.mercury.shipment.rto;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the Shipment class
 *
 */
@RunWith(JMockit.class)
public class ShipmentTest {

    public ShipmentTest() {
    }

    /**
     * Test of getId method, of class Shipment.
     */
    @Test
    public void testGetId() {
        System.out.println("testGetId");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getId() == null);
    }

    /**
     * Test of setId method, of class Shipment.
     */
    @Test
    public void testSetId() {
        System.out.println("testSetId");
        Shipment instance = new Shipment();
        instance.setId("1");
        Assert.assertTrue(instance.getId().equals("1"));
    }

    /**
     * Test of getBillOfLadingNumber method, of class Shipment.
     */
    @Test
    public void testGetBillOfLadingNumber() {
        System.out.println("testGetBillOfLadingNumber");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getBillOfLadingNumber() == null);
    }

    /**
     * Test of setBillOfLadingNumber method, of class Shipment.
     */
    @Test
    public void testSetBillOfLadingNumber() {
        System.out.println("testSetBillOfLadingNumber");
        Shipment instance = new Shipment();
        instance.setBillOfLadingNumber("abcd");
        Assert.assertTrue(instance.getBillOfLadingNumber().equals("abcd"));
    }

    /**
     * Test of getSource method, of class Shipment.
     */
    @Test
    public void testGetSource() {
        System.out.println("testGetSource");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getSource() == null);
    }

    /**
     * Test of setSource method, of class Shipment.
     */
    @Test
    public void testSetSource() {
        System.out.println("testSetSource");
        Shipment instance = new Shipment();
        instance.setSource("inttra");
        Assert.assertTrue(instance.getSource().equals("inttra"));
    }

    /**
     * Test of getScac method, of class Shipment.
     */
    @Test
    public void testGetScac() {
        System.out.println("testGetScac");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getScac() == null);
    }

    /**
     * Test of setScac method, of class Shipment.
     */
    @Test
    public void testSetScac() {
        System.out.println("testSetScac");
        Shipment instance = new Shipment();
        instance.setScac("scac");
        Assert.assertTrue(instance.getScac().equals("scac"));
    }

    /**
     * Test of getCarrierName method, of class Shipment.
     */
    @Test
    public void testGetCarrierName() {
        System.out.println("testGetCarrierName");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getCarrierName() == null);
    }

    /**
     * Test of setCarrierName method, of class Shipment.
     */
    @Test
    public void testSetCarrierName() {
        System.out.println("testSetCarrierName");
        Shipment instance = new Shipment();
        instance.setCarrierName("carrierName");
        Assert.assertTrue(instance.getCarrierName().equals("carrierName"));
    }

    /**
     * Test of getMoveType method, of class Shipment.
     */
    @Test
    public void testGetMoveType() {
        System.out.println("testGetMoveType");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getMoveType() == null);
    }

    /**
     * Test of setMoveType method, of class Shipment.
     */
    @Test
    public void testSetMoveType() {
        System.out.println("testSetMoveType");
        Shipment instance = new Shipment();
        instance.setMoveType("type");
        Assert.assertTrue(instance.getMoveType().equals("type"));
    }

    /**
     * Test of getBooking method, of class Shipment.
     */
    @Test
    public void testGetBooking() {
        System.out.println("testGetBooking");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getBooking() == null);
    }

    /**
     * Test of setBooking method, of class Shipment.
     */
    @Test
    public void testSetBooking() {
        System.out.println("testSetBooking");
        Shipment instance = new Shipment();
        Booking booking = new Booking();
        ArrayList<Booking> bookingList = Lists.newArrayList(booking);
        instance.setBooking(bookingList);
        Assert.assertTrue(instance.getBooking().equals(bookingList));
    }

    /**
     * Test of getSi method, of class Shipment.
     */
    @Test
    public void testGetSi() {
        System.out.println("testGetSi");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getSi() == null);
    }

    /**
     * Test of setSi method, of class Shipment.
     */
    @Test
    public void testSetSi() {
        System.out.println("testSetSi");
        Shipment instance = new Shipment();
        Si si = new Si();
        List<Si> siList = Lists.newArrayList(si);
        instance.setSi(siList);
        Assert.assertTrue(instance.getSi().equals(siList));
    }

}
