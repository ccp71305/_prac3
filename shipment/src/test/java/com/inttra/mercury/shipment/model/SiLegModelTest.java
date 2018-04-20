package com.inttra.mercury.shipment.model;

import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class SiLegModelTest {

    public SiLegModelTest() {
    }

    /**
     * Test of getSequenceNumber method, of class SiLegModel.
     */
    @Test
    public void testGetSequenceNumber() {
        System.out.println("testGetSequenceNumber");
        SiLegModel instance = new SiLegModel();
        Assert.assertTrue(instance.getSequenceNumber() == null);
    }

    /**
     * Test of setSequenceNumber method, of class SiLegModel.
     */
    @Test
    public void testSetSequenceNumber() {
        System.out.println("testSetSequenceNumber");
        SiLegModel instance = new SiLegModel();
        instance.setSequenceNumber("sequenceNumber");
        Assert.assertTrue(instance.getSequenceNumber().equals("sequenceNumber"));
    }

    /**
     * Test of getConveryanceReferenceNumber method, of class SiLegModel.
     */
    @Test
    public void testGetConveyanceReferenceNumber() {
        System.out.println("testGetConveyanceReferenceNumber");
        SiLegModel instance = new SiLegModel();
        Assert.assertTrue(instance.getConveyanceReferenceNumber() == null);
    }

    /**
     * Test of setConveryanceReferenceNumber method, of class SiLegModel.
     */
    @Test
    public void testSetConveyanceReferenceNumber() {
        System.out.println("testSetConveyanceReferenceNumber");
        SiLegModel instance = new SiLegModel();
        instance.setConveyanceReferenceNumber("conveyanceReferenceNumber");
        Assert.assertTrue(instance.getConveyanceReferenceNumber().equals("conveyanceReferenceNumber"));
    }

    /**
     * Test of getLloydsNumber method, of class SiLegModel.
     */
    @Test
    public void testGetLloydsNumber() {
        System.out.println("testGetLloydsNumber");
        SiLegModel instance = new SiLegModel();
        Assert.assertTrue(instance.getLloydsNumber() == null);
    }

    /**
     * Test of setLloydsNumber method, of class SiLegModel.
     */
    @Test
    public void testSetLloydsNumber() {
        System.out.println("testSetLloydsNumber");
        SiLegModel instance = new SiLegModel();
        instance.setLloydsNumber("lloydsNumber");
        Assert.assertTrue(instance.getLloydsNumber().equals("lloydsNumber"));
    }

    /**
     * Test of getStageType method, of class SiLegModel.
     */
    @Test
    public void testGetStageType() {
        System.out.println("testGetStageType");
        SiLegModel instance = new SiLegModel();
        Assert.assertTrue(instance.getStageType() == null);
    }

    /**
     * Test of setStageType method, of class SiLegModel.
     */
    @Test
    public void testSetStageType() {
        System.out.println("testSetStageType");
        SiLegModel instance = new SiLegModel();
        instance.setStageType("stageType");
        Assert.assertTrue(instance.getStageType().equals("stageType"));
    }

    /**
     * Test of getTransportType method, of class SiLegModel.
     */
    @Test
    public void testGetTransportType() {
        System.out.println("testGetTransportType");
        SiLegModel instance = new SiLegModel();
        Assert.assertTrue(instance.getTransportType() == null);
    }

    /**
     * Test of setTransportType method, of class SiLegModel.
     */
    @Test
    public void testSetTransportType() {
        System.out.println("testSetTransportType");
        SiLegModel instance = new SiLegModel();
        instance.setTransportType("transportType");
        Assert.assertTrue(instance.getTransportType().equals("transportType"));
    }

    /**
     * Test of getDeparture method, of class SiLegModel.
     */
    @Test
    public void testGetDeparture() {
        System.out.println("testGetDeparture");
        SiLegModel instance = new SiLegModel();
        Assert.assertTrue(instance.getDeparture() == null);
    }

    /**
     * Test of setDeparture method, of class SiLegModel.
     */
    @Test
    public void testSetDeparture() {
        System.out.println("testSetDeparture");
        SiLegModel instance = new SiLegModel();
        SiLocationModel siLocationModel = new SiLocationModel();
        instance.setDeparture(siLocationModel);
        Assert.assertTrue(instance.getDeparture().equals(siLocationModel));
    }

    /**
     * Test of getArrival method, of class SiLegModel.
     */
    @Test
    public void testGetArrival() {
        System.out.println("testGetArrival");
        SiLegModel instance = new SiLegModel();
        Assert.assertTrue(instance.getArrival() == null);
    }

    /**
     * Test of setArrival method, of class SiLegModel.
     */
    @Test
    public void testSetArrival() {
        System.out.println("testSetArrival");
        SiLegModel instance = new SiLegModel();
        SiLocationModel siLocationModel = new SiLocationModel();
        instance.setArrival(siLocationModel);
        Assert.assertTrue(instance.getArrival().equals(siLocationModel));
    }

}
