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
        System.out.println("testGetSequenceNumber");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getSequenceNumber() == null);
    }

    /**
     * Test of setSequenceNumber method, of class BookingLeg.
     */
    @Test
    public void testSetSequenceNumber() {
        System.out.println("testSetSequenceNumber");
        BookingLeg instance = new BookingLeg();
        instance.setSequenceNumber("1");
        Assert.assertTrue(instance.getSequenceNumber().equals("1"));
    }

    /**
     * Test of getTransportName method, of class BookingLeg.
     */
    @Test
    public void testGetTransportName() {
        System.out.println("testGetTransportName");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getTransportName() == null);
    }

    /**
     * Test of setTransportName method, of class BookingLeg.
     */
    @Test
    public void testSetTransportName() {
        System.out.println("testSetTransportName");
        BookingLeg instance = new BookingLeg();
        instance.setTransportName("transportName");
        Assert.assertTrue(instance.getTransportName().equals("transportName"));
    }

    /**
     * Test of getLloydsNumber method, of class BookingLeg.
     */
    @Test
    public void testGetLloydsNumber() {
        System.out.println("testGetLloydsNumber");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getLloydsNumber() == null);
    }

    /**
     * Test of setLloydsNumber method, of class BookingLeg.
     */
    @Test
    public void testSetLloydsNumber() {
        System.out.println("testSetLloydsNumber");
        BookingLeg instance = new BookingLeg();
        instance.setLloydsNumber("lloydsNumber");
        Assert.assertTrue(instance.getLloydsNumber().equals("lloydsNumber"));
    }

    /**
     * Test of getConveyanceNumber method, of class BookingLeg.
     */
    @Test
    public void testGetConveyanceNumber() {
        System.out.println("testGetConveyanceNumber");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getConveyanceNumber() == null);
    }

    /**
     * Test of setConveyanceNumber method, of class BookingLeg.
     */
    @Test
    public void testSetConveyanceNumber() {
        System.out.println("testSetConveyanceNumber");
        BookingLeg instance = new BookingLeg();
        instance.setConveyanceNumber("converyanceNumber");
        Assert.assertTrue(instance.getConveyanceNumber().equals("converyanceNumber"));
    }

    /**
     * Test of getStageType method, of class BookingLeg.
     */
    @Test
    public void testGetStageType() {
        System.out.println("testGetStageType");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getStageType() == null);
    }

    /**
     * Test of setStageType method, of class BookingLeg.
     */
    @Test
    public void testSetStageType() {
        System.out.println("testSetStageType");
        BookingLeg instance = new BookingLeg();
        instance.setStageType("stageType");
        Assert.assertTrue(instance.getStageType().equals("stageType"));
    }

    /**
     * Test of getMode method, of class BookingLeg.
     */
    @Test
    public void testGetMode() {
        System.out.println("testGetMode");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getMode() == null);
    }

    /**
     * Test of setMode method, of class BookingLeg.
     */
    @Test
    public void testSetMode() {
        System.out.println("testSetMode");
        BookingLeg instance = new BookingLeg();
        instance.setMode("mode");
        Assert.assertTrue(instance.getMode().equals("mode"));
    }

    /**
     * Test of getMeans method, of class BookingLeg.
     */
    @Test
    public void testGetMeans() {
        System.out.println("testGetMeans");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getMeans() == null);
    }

    /**
     * Test of setMeans method, of class BookingLeg.
     */
    @Test
    public void testSetMeans() {
        System.out.println("testSetMeans");
        BookingLeg instance = new BookingLeg();
        instance.setMeans("means");
        Assert.assertTrue(instance.getMeans().equals("means"));
    }

    /**
     * Test of getDeparture method, of class BookingLeg.
     */
    @Test
    public void testGetDeparture() {
        System.out.println("testGetDeparture");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getDeparture() == null);
    }

    /**
     * Test of setDeparture method, of class BookingLeg.
     */
    @Test
    public void testSetDeparture() {
        System.out.println("testSetDeparture");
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
        System.out.println("testGetArrival");
        BookingLeg instance = new BookingLeg();
        Assert.assertTrue(instance.getArrival() == null);
    }

    /**
     * Test of setArrival method, of class BookingLeg.
     */
    @Test
    public void testSetArrival() {
        System.out.println("testSetArrival");
        BookingLocationDetail bookingLocationDetail = new BookingLocationDetail();
        BookingLeg instance = new BookingLeg();
        instance.setArrival(bookingLocationDetail);
        Assert.assertTrue(instance.getArrival().equals(bookingLocationDetail));
    }

}
