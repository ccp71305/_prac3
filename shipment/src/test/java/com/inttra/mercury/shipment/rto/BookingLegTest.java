package com.inttra.mercury.shipment.rto;

import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the BookingLeg class
 *
 */
@RunWith(JMockit.class)
public class BookingLegTest {

    public BookingLegTest() {
    }

    /**
     * Test of getSequenceNumber method, of class BookingLeg.
     */
    @Test
    public void testGetSequenceNumber() {
        System.out.println("getSequenceNumber");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getSequenceNumber() == null);
    }

    /**
     * Test of setSequenceNumber method, of class BookingLeg.
     */
    @Test
    public void testSetSequenceNumber() {
        System.out.println("setSequenceNumber");
        BookingLeg instance = new BookingLeg();
        instance.setSequenceNumber(1);
        Assert.assertTrue(instance.getSequenceNumber() == 1);
    }

    /**
     * Test of getTransportName method, of class BookingLeg.
     */
    @Test
    public void testGetTransportName() {
        System.out.println("getTransportName");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getTransportName() == null);
    }

    /**
     * Test of setTransportName method, of class BookingLeg.
     */
    @Test
    public void testSetTransportName() {
        System.out.println("setTransportName");
        BookingLeg instance = new BookingLeg();
        instance.setTransportName("transportName");
        Assert.assertTrue(instance.getTransportName().equals("transportName"));
    }

    /**
     * Test of getLloydsNumber method, of class BookingLeg.
     */
    @Test
    public void testGetLloydsNumber() {
        System.out.println("getLloydsNumber");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getLloydsNumber() == null);
    }

    /**
     * Test of setLloydsNumber method, of class BookingLeg.
     */
    @Test
    public void testSetLloydsNumber() {
        System.out.println("setLloydsNumber");
        BookingLeg instance = new BookingLeg();
        instance.setLloydsNumber("lloydsNumber");
        Assert.assertTrue(instance.getLloydsNumber().equals("lloydsNumber"));
    }

    /**
     * Test of getConveyanceNumber method, of class BookingLeg.
     */
    @Test
    public void testGetConveyanceNumber() {
        System.out.println("getConveyanceNumber");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getConveyanceNumber() == null);
    }

    /**
     * Test of setConveyanceNumber method, of class BookingLeg.
     */
    @Test
    public void testSetConveyanceNumber() {
        System.out.println("setConveyanceNumber");
        BookingLeg instance = new BookingLeg();
        instance.setConveyanceNumber("converyanceNumber");
        Assert.assertTrue(instance.getConveyanceNumber().equals("converyanceNumber"));
    }

    /**
     * Test of getStageType method, of class BookingLeg.
     */
    @Test
    public void testGetStageType() {
        System.out.println("getStageType");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getStageType() == null);
    }

    /**
     * Test of setStageType method, of class BookingLeg.
     */
    @Test
    public void testSetStageType() {
        System.out.println("setStageType");
        BookingLeg instance = new BookingLeg();
        instance.setStageType("stageType");
        Assert.assertTrue(instance.getStageType().equals("stageType"));
    }

    /**
     * Test of getMode method, of class BookingLeg.
     */
    @Test
    public void testGetMode() {
        System.out.println("getMode");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getMode() == null);
    }

    /**
     * Test of setMode method, of class BookingLeg.
     */
    @Test
    public void testSetMode() {
        System.out.println("setMode");
        BookingLeg instance = new BookingLeg();
        instance.setMode("mode");
        Assert.assertTrue(instance.getMode().equals("mode"));
    }

    /**
     * Test of getMeans method, of class BookingLeg.
     */
    @Test
    public void testGetMeans() {
        System.out.println("getMeans");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getMeans() == null);
    }

    /**
     * Test of setMeans method, of class BookingLeg.
     */
    @Test
    public void testSetMeans() {
        System.out.println("setMeans");
        BookingLeg instance = new BookingLeg();
        instance.setMeans("means");
        Assert.assertTrue(instance.getMeans().equals("means"));
    }

    /**
     * Test of getDeparture method, of class BookingLeg.
     */
    @Test
    public void testGetDeparture() {
        System.out.println("getDeparture");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getDeparture() == null);
    }

    /**
     * Test of setDeparture method, of class BookingLeg.
     */
    @Test
    public void testSetDeparture() {
        System.out.println("setDeparture");
        BookingLocationDetail bookingLocationDetail = new BookingLocationDetail();
        BookingLeg instance = new BookingLeg();
        instance.setDeparture(bookingLocationDetail);
        Assert.assertTrue(instance.getDeparture().equals(bookingLocationDetail));
    }

    /**
     * Test of getArrival method, of class BookingLeg.
     */
    @Test
    public void testGetArrival() {
        System.out.println("getArrival");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getArrival() == null);
    }

    /**
     * Test of setArrival method, of class BookingLeg.
     */
    @Test
    public void testSetArrival() {
        System.out.println("setArrival");
        BookingLocationDetail bookingLocationDetail = new BookingLocationDetail();
        BookingLeg instance = new BookingLeg();
        instance.setArrival(bookingLocationDetail);
        Assert.assertTrue(instance.getArrival().equals(bookingLocationDetail));
    }

}
