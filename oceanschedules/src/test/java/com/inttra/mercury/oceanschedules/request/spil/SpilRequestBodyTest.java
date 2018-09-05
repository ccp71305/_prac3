package com.inttra.mercury.oceanschedules.request.spil;

import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class SpilRequestBodyTest {

    public SpilRequestBodyTest() {
    }

    /**
     * Test of getPlatform method, of class SpilRequestBody.
     */
    @Test
    public void testGetPlatform() {
        System.out.println("testGetPlatform");
        SpilRequestBody instance = new SpilRequestBody();
        Assert.assertNull(instance.getPlatform());
    }

    /**
     * Test of getUnLoadPortId method, of class SpilRequestBody.
     */
    @Test
    public void testGetUnLoadPortId() {
        System.out.println("testGetUnLoadPortId");
        SpilRequestBody instance = new SpilRequestBody();
        Assert.assertNull(instance.getUnLoadPortId());
    }

    /**
     * Test of getUnDiscPortId method, of class SpilRequestBody.
     */
    @Test
    public void testGetUnDiscPortId() {
        System.out.println("testGetUnDiscPortId");
        SpilRequestBody instance = new SpilRequestBody();
        Assert.assertNull(instance.getUnDiscPortId());
    }

    /**
     * Test of getStartDate method, of class SpilRequestBody.
     */
    @Test
    public void testGetStartDate() {
        System.out.println("testGetStartDate");
        SpilRequestBody instance = new SpilRequestBody();
        Assert.assertNull(instance.getStartDate());
    }

    /**
     * Test of getEndDate method, of class SpilRequestBody.
     */
    @Test
    public void testGetEndDate() {
        System.out.println("testGetEndDate");
        SpilRequestBody instance = new SpilRequestBody();
        Assert.assertNull(instance.getEndDate());
    }

    /**
     * Test of setPlatform method, of class SpilRequestBody.
     */
    @Test
    public void testSetPlatform() {
        System.out.println("testSetPlatform");
        SpilRequestBody instance = new SpilRequestBody();
        instance.setPlatform("platform");
        Assert.assertEquals("platform", instance.getPlatform());
    }

    /**
     * Test of setUnLoadPortId method, of class SpilRequestBody.
     */
    @Test
    public void testSetUnLoadPortId() {
        System.out.println("testSetUnLoadPortId");
        SpilRequestBody instance = new SpilRequestBody();
        instance.setUnLoadPortId("unloadport");
        Assert.assertEquals("unloadport", instance.getUnLoadPortId());
    }

    /**
     * Test of setUnDiscPortId method, of class SpilRequestBody.
     */
    @Test
    public void testSetUnDiscPortId() {
        System.out.println("testSetUnDiscPortId");
        SpilRequestBody instance = new SpilRequestBody();
        instance.setUnDiscPortId("unDiscPortId");
        Assert.assertEquals("unDiscPortId", instance.getUnDiscPortId());
    }

    /**
     * Test of setStartDate method, of class SpilRequestBody.
     */
    @Test
    public void testSetStartDate() {
        System.out.println("testSetStartDate");
        SpilRequestBody instance = new SpilRequestBody();
        instance.setStartDate("startDate");
        Assert.assertEquals("startDate", instance.getStartDate());
    }

    /**
     * Test of setEndDate method, of class SpilRequestBody.
     */
    @Test
    public void testSetEndDate() {
        System.out.println("testSetEndDate");
        SpilRequestBody instance = new SpilRequestBody();
        instance.setEndDate("endDate");
        Assert.assertEquals("endDate", instance.getEndDate());
    }

}
