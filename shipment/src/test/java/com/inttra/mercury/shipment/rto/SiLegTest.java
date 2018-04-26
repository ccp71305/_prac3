package com.inttra.mercury.shipment.rto;

import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the SiLeg class
 *
 */
@RunWith(JMockit.class)
public class SiLegTest {

    public SiLegTest() {
    }

    /**
     * Test of getSequenceNumber method, of class SiLeg.
     */
    @Test
    public void testGetSequenceNumber() {
        System.out.println("testGetSequenceNumber");
        SiLeg instance = new SiLeg();
        Assert.assertTrue(instance.getSequenceNumber() == null);
    }

    /**
     * Test of setSequenceNumber method, of class SiLeg.
     */
    @Test
    public void testSetSequenceNumber() {
        System.out.println("testSetSequenceNumber");
        SiLeg instance = new SiLeg();
        instance.setSequenceNumber("1");
        Assert.assertTrue(instance.getSequenceNumber().equals("1"));
    }

    /**
     * Test of getTransportName method, of class SiLeg.
     */
    @Test
    public void testGetTransportName() {
        System.out.println("testGetTransportName");
        SiLeg instance = new SiLeg();
        Assert.assertTrue(instance.getTransportName() == null);
    }

    /**
     * Test of setTransportName method, of class SiLeg.
     */
    @Test
    public void testSetTransportName() {
        System.out.println("testSetTransportName");
        SiLeg instance = new SiLeg();
        instance.setTransportName("transportName");
        Assert.assertTrue(instance.getTransportName().equals("transportName"));
    }

    /**
     * Test of getLloydsNumber method, of class SiLeg.
     */
    @Test
    public void testGetLloydsNumber() {
        System.out.println("testGetLloydsNumber");
        SiLeg instance = new SiLeg();
        Assert.assertTrue(instance.getLloydsNumber() == null);
    }

    /**
     * Test of setLloydsNumber method, of class SiLeg.
     */
    @Test
    public void testSetLloydsNumber() {
        System.out.println("testSetLloydsNumber");
        SiLeg instance = new SiLeg();
        instance.setLloydsNumber("lloydsNumber");
        Assert.assertTrue(instance.getLloydsNumber().equals("lloydsNumber"));
    }

    /**
     * Test of getConveyanceNumber method, of class SiLeg.
     */
    @Test
    public void testGetConveyanceNumber() {
        System.out.println("testGetConveyanceNumber");
        SiLeg instance = new SiLeg();
        Assert.assertTrue(instance.getConveyanceNumber() == null);
    }

    /**
     * Test of setConveyanceNumber method, of class SiLeg.
     */
    @Test
    public void testSetConveyanceNumber() {
        System.out.println("testSetConveyanceNumber");
        SiLeg instance = new SiLeg();
        instance.setConveyanceNumber("converyanceNumber");
        Assert.assertTrue(instance.getConveyanceNumber().equals("converyanceNumber"));
    }

    /**
     * Test of getStageType method, of class SiLeg.
     */
    @Test
    public void testGetStageType() {
        System.out.println("testGetStageType");
        SiLeg instance = new SiLeg();
        Assert.assertTrue(instance.getStageType() == null);
    }

    /**
     * Test of setStageType method, of class SiLeg.
     */
    @Test
    public void testSetStageType() {
        System.out.println("testSetStageType");
        SiLeg instance = new SiLeg();
        instance.setStageType("stageType");
        Assert.assertTrue(instance.getStageType().equals("stageType"));
    }

    /**
     * Test of getDeparture method, of class SiLeg.
     */
    @Test
    public void testGetDeparture() {
        System.out.println("testGetDeparture");
        SiLeg instance = new SiLeg();
        Assert.assertTrue(instance.getDeparture() == null);
    }

    /**
     * Test of setDeparture method, of class SiLeg.
     */
    @Test
    public void testSetDeparture() {
        System.out.println("testSetDeparture");
        SiLocationDetail siLocationDetail = new SiLocationDetail();
        SiLeg instance = new SiLeg();
        instance.setDeparture(siLocationDetail);
        Assert.assertTrue(instance.getDeparture().equals(siLocationDetail));
    }

    /**
     * Test of getArrival method, of class SiLeg.
     */
    @Test
    public void testGetArrival() {
        System.out.println("testGetArrival");
        SiLeg instance = new SiLeg();
        Assert.assertTrue(instance.getArrival() == null);
    }

    /**
     * Test of setArrival method, of class SiLeg.
     */
    @Test
    public void testSetArrival() {
        System.out.println("testSetArrival");
        SiLocationDetail siLocationDetail = new SiLocationDetail();
        SiLeg instance = new SiLeg();
        instance.setArrival(siLocationDetail);
        Assert.assertTrue(instance.getArrival().equals(siLocationDetail));
    }

}
