package com.inttra.mercury.shipment.rto;

import com.google.common.collect.Lists;
import java.time.ZonedDateTime;
import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the Si class
 *
 */
@RunWith(JMockit.class)
public class SiTest {

    public SiTest() {
    }

    /**
     * Test of getOcbnNumber method, of class Si.
     */
    @Test
    public void testGetOcbnNumber() {
        System.out.println("testGetOcbnNumber");
        Si instance = new Si();
        Assert.assertTrue(instance.getOcbnNumber() == null);
    }

    /**
     * Test of setOcbnNumber method, of class Si.
     */
    @Test
    public void testSetOcbnNumber() {
        System.out.println("testSetOcbnNumber");
        Si instance = new Si();
        instance.setOcbnNumber("ocbnNumber");
        Assert.assertTrue(instance.getOcbnNumber().equals("ocbnNumber"));
    }

    /**
     * Test of getCreationDate method, of class Si.
     */
    @Test
    public void testGetCreationDate() {
        System.out.println("testGetCreationDate");
        Si instance = new Si();
        Assert.assertTrue(instance.getCreationDate() == null);
    }

    /**
     * Test of setCreationDate method, of class Si.
     */
    @Test
    public void testSetCreationDate() {
        System.out.println("testSetCreationDate");
        Si instance = new Si();
        ZonedDateTime creationDate = ZonedDateTime.now();
        instance.setCreationDate(creationDate);
        Assert.assertTrue(instance.getCreationDate().equals(creationDate));
    }

    /**
     * Test of getVersionDate method, of class Si.
     */
    @Test
    public void testGetVersionDate() {
        System.out.println("testGetVersionDate");
        Si instance = new Si();
        Assert.assertTrue(instance.getVersionDate() == null);
    }

    /**
     * Test of setVersionDate method, of class Si.
     */
    @Test
    public void testSetVersionDate() {
        System.out.println("testSetVersionDate");
        Si instance = new Si();
        ZonedDateTime versionDate = ZonedDateTime.now();
        instance.setVersionDate(versionDate);
        Assert.assertTrue(instance.getVersionDate().equals(versionDate));
    }

    /**
     * Test of getCurrentStatus method, of class Si.
     */
    @Test
    public void testGetCurrentStatus() {
        System.out.println("testGetCurrentStatus");
        Si instance = new Si();
        Assert.assertTrue(instance.getCurrentStatus() == null);
    }

    /**
     * Test of setCurrentStatus method, of class Si.
     */
    @Test
    public void testSetCurrentStatus() {
        System.out.println("testSetCurrentStatus");
        Si instance = new Si();
        instance.setCurrentStatus("status");
        Assert.assertTrue(instance.getCurrentStatus().equals("status"));
    }

    /**
     * Test of getMoveType method, of class Shipment.
     */
    @Test
    public void testGetMoveType() {
        System.out.println("testGetMoveType");
        Si instance = new Si();
        Assert.assertTrue(instance.getMoveType() == null);
    }

    /**
     * Test of setMoveType method, of class Shipment.
     */
    @Test
    public void testSetMoveType() {
        System.out.println("testSetMoveType");
        Si instance = new Si();
        instance.setMoveType("type");
        Assert.assertTrue(instance.getMoveType().equals("type"));
    }

    /**
     * Test of getLegs method, of class Si.
     */
    @Test
    public void testGetLegs() {
        System.out.println("testGetLegs");
        Si instance = new Si();
        Assert.assertTrue(instance.getLegs() == null);
    }

    /**
     * Test of setLegs method, of class Si.
     */
    @Test
    public void testSetLegs() {
        System.out.println("testSetLegs");
        Si instance = new Si();
        instance.setLegs(Lists.newArrayList(new SiLeg()));
        Assert.assertTrue(instance.getLegs().size() == 1);
    }

    /**
     * Test of getContainers method, of class Si.
     */
    @Test
    public void testGetContainers() {
        System.out.println("testGetContainers");
        Si instance = new Si();
        Assert.assertTrue(instance.getContainers() == null);
    }

    /**
     * Test of setContainers method, of class Si.
     */
    @Test
    public void testSetContainers() {
        System.out.println("testSetContainers");
        Si instance = new Si();
        instance.setContainers(Lists.newArrayList(new SiContainer()));
        Assert.assertTrue(instance.getContainers().size() == 1);
    }

}
