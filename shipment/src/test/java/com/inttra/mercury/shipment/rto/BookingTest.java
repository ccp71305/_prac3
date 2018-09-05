package com.inttra.mercury.shipment.rto;

import com.google.common.collect.Lists;
import java.time.ZonedDateTime;
import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the Booking class
 *
 */
@RunWith(JMockit.class)
public class BookingTest {

    public BookingTest() {
    }

    /**
     * Test of getOcbnNumber method, of class Booking.
     */
    @Test
    public void testGetOcbnNumber() {
        System.out.println("testGetOcbnNumber");
        Booking instance = new Booking();
        Assert.assertTrue(instance.getOcbnNumber() == null);
    }

    /**
     * Test of setOcbnNumber method, of class Booking.
     */
    @Test
    public void testSetOcbnNumber() {
        System.out.println("testSetOcbnNumber");
        Booking instance = new Booking();
        instance.setOcbnNumber("someOcbnNumber");
        Assert.assertTrue(instance.getOcbnNumber().equals("someOcbnNumber"));
    }

    /**
     * Test of getCreationDate method, of class Booking.
     */
    @Test
    public void testGetCreationDate() {
        System.out.println("testGetCreationDate");
        Booking instance = new Booking();
        Assert.assertTrue(instance.getCreationDate() == null);
    }

    /**
     * Test of setCreationDate method, of class Booking.
     */
    @Test
    public void testSetCreationDate() {
        System.out.println("testSetCreationDate");
        Booking instance = new Booking();
        ZonedDateTime currentDate = ZonedDateTime.now();
        instance.setCreationDate(currentDate);
        Assert.assertTrue(instance.getCreationDate().equals(currentDate));
    }

    /**
     * Test of getVersionDate method, of class Booking.
     */
    @Test
    public void testGetVersionDate() {
        System.out.println("testGetVersionDate");
        Booking instance = new Booking();
        Assert.assertTrue(instance.getVersionDate() == null);
    }

    /**
     * Test of setVersionDate method, of class Booking.
     */
    @Test
    public void testSetVersionDate() {
        System.out.println("testSetVersionDate");
        Booking instance = new Booking();
        ZonedDateTime currentDate = ZonedDateTime.now();
        instance.setVersionDate(currentDate);
        Assert.assertTrue(instance.getVersionDate().equals(currentDate));
    }

    /**
     * Test of getCurrentStatus method, of class Booking.
     */
    @Test
    public void testGetCurrentStatus() {
        System.out.println("testGetCurrentStatus");
        Booking instance = new Booking();
        Assert.assertTrue(instance.getCurrentStatus() == null);
    }

    /**
     * Test of setCurrentStatus method, of class Booking.
     */
    @Test
    public void testSetCurrentStatus() {
        System.out.println("testSetCurrentStatus");
        Booking instance = new Booking();
        instance.setCurrentStatus("someStatus");
        Assert.assertTrue(instance.getCurrentStatus().equals("someStatus"));
    }

    /**
     * Test of getMoveType method, of class Shipment.
     */
    @Test
    public void testGetMoveType() {
        System.out.println("testGetMoveType");
        Booking instance = new Booking();
        Assert.assertTrue(instance.getMoveType() == null);
    }

    /**
     * Test of setMoveType method, of class Shipment.
     */
    @Test
    public void testSetMoveType() {
        System.out.println("testSetMoveType");
        Booking instance = new Booking();
        instance.setMoveType("type");
        Assert.assertTrue(instance.getMoveType().equals("type"));
    }

    /**
     * Test of getLegs method, of class Booking.
     */
    @Test
    public void testGetLegs() {
        System.out.println("testGetLegs");
        Booking instance = new Booking();
        Assert.assertTrue(instance.getLegs() == null);
    }

    /**
     * Test of setLegs method, of class Booking.
     */
    @Test
    public void testSetLegs() {
        System.out.println("testSetLegs");
        Booking instance = new Booking();
        instance.setLegs(Lists.newArrayList(new BookingLeg()));
        Assert.assertTrue(instance.getLegs().size() == 1);
    }

    /**
     * Test of getContainers method, of class Booking.
     */
    @Test
    public void testGetContainers() {
        System.out.println("testGetContainers");
        Booking instance = new Booking();
        Assert.assertTrue(instance.getContainers() == null);
    }

    /**
     * Test of setContainers method, of class Booking.
     */
    @Test
    public void testSetContainers() {
        System.out.println("testSetContainers");
        Booking instance = new Booking();
        instance.setContainers(Lists.newArrayList(new BookingContainer()));
        Assert.assertTrue(instance.getContainers().size() == 1);
    }

}
