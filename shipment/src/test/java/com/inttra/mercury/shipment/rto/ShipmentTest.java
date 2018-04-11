package com.inttra.mercury.shipment.rto;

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
        System.out.println("getId");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getId() == null);
    }

    /**
     * Test of setId method, of class Shipment.
     */
    @Test
    public void testSetId() {
        System.out.println("setId");
        Shipment instance = new Shipment();
        instance.setId("1");
        Assert.assertTrue(instance.getId().equals("1"));
    }

    /**
     * Test of getBillOfLadingNumber method, of class Shipment.
     */
    @Test
    public void testGetBillOfLadingNumber() {
        System.out.println("getBillOfLadingNumber");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getBillOfLadingNumber() == null);
    }

    /**
     * Test of setBillOfLadingNumber method, of class Shipment.
     */
    @Test
    public void testSetBillOfLadingNumber() {
        System.out.println("setBillOfLadingNumber");
        Shipment instance = new Shipment();
        instance.setBillOfLadingNumber("abcd");
        Assert.assertTrue(instance.getBillOfLadingNumber().equals("abcd"));
    }

    /**
     * Test of getSource method, of class Shipment.
     */
    @Test
    public void testGetSource() {
        System.out.println("getSource");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getSource() == null);
    }

    /**
     * Test of setSource method, of class Shipment.
     */
    @Test
    public void testSetSource() {
        System.out.println("setSource");
        Shipment instance = new Shipment();
        instance.setSource("inttra");
        Assert.assertTrue(instance.getSource().equals("inttra"));
    }

    /**
     * Test of getScac method, of class Shipment.
     */
    @Test
    public void testGetScac() {
        System.out.println("getScac");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getScac() == null);
    }

    /**
     * Test of setScac method, of class Shipment.
     */
    @Test
    public void testSetScac() {
        System.out.println("setScac");
        Shipment instance = new Shipment();
        instance.setScac("scac");
        Assert.assertTrue(instance.getScac().equals("scac"));
    }

    /**
     * Test of getCarrierName method, of class Shipment.
     */
    @Test
    public void testGetCarrierName() {
        System.out.println("getCarrierName");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getCarrierName() == null);
    }

    /**
     * Test of setCarrierName method, of class Shipment.
     */
    @Test
    public void testSetCarrierName() {
        System.out.println("setCarrierName");
        Shipment instance = new Shipment();
        instance.setCarrierName("carrierName");
        Assert.assertTrue(instance.getCarrierName().equals("carrierName"));
    }

    /**
     * Test of getMoveType method, of class Shipment.
     */
    @Test
    public void testGetMoveType() {
        System.out.println("getMoveType");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getMoveType() == null);
    }

    /**
     * Test of setMoveType method, of class Shipment.
     */
    @Test
    public void testSetMoveType() {
        System.out.println("setMoveType");
        Shipment instance = new Shipment();
        instance.setMoveType("type");
        Assert.assertTrue(instance.getMoveType().equals("type"));
    }

    /**
     * Test of getBooking method, of class Shipment.
     */
    @Test
    public void testGetBooking() {
        System.out.println("getBooking");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getBooking() == null);
    }

    /**
     * Test of setBooking method, of class Shipment.
     */
    @Test
    public void testSetBooking() {
        System.out.println("setBooking");
        Shipment instance = new Shipment();
        Booking booking = new Booking();
        instance.setBooking(booking);
        Assert.assertTrue(instance.getBooking().equals(booking));
    }

    /**
     * Test of getSi method, of class Shipment.
     */
    @Test
    public void testGetSi() {
        System.out.println("getSi");
        Shipment instance = new Shipment();
        Assert.assertTrue(instance.getSi() == null);
    }

    /**
     * Test of setSi method, of class Shipment.
     */
    @Test
    public void testSetSi() {
        System.out.println("setSi");
        Shipment instance = new Shipment();
        Si si = new Si();
        instance.setSi(si);
        Assert.assertTrue(instance.getSi().equals(si));
    }

}
