package com.inttra.mercury.oceanschedules.process.outbound.schedule;

import java.time.LocalDateTime;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the SchedulePortPair class
 *
 */
@RunWith(JMockit.class)
public class SchedulePortPairTest {

    public SchedulePortPairTest() {
    }

    /**
     * Test of getId method, of class SchedulePortPair.
     */
    @Test
    public void testGetIdNull() {
        System.out.println("testGetIdNull");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        Assert.assertNull(schedulePortPair.getId());
    }

    /**
     * Test of setId method, of class SchedulePortPair.
     */
    @Test
    public void testSetIdSuccess() {
        System.out.println("testSetIdSuccess");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setId("myId");
        Assert.assertEquals("myId", schedulePortPair.getId());
    }

    /**
     * Test of getVoyageNumber method, of class SchedulePortPair.
     */
    @Test
    public void testGetVoyageNumberNull() {
        System.out.println("testGetVoyageNumberNull");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        Assert.assertNull(schedulePortPair.getVoyageNumber());
    }

    /**
     * Test of setVoyageNumber method, of class SchedulePortPair.
     */
    @Test
    public void testSetVoyageNumberSuccess() {
        System.out.println("testSetVoyageNumberSuccess");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setVoyageNumber("myVoyageNumber");
        Assert.assertEquals("myVoyageNumber", schedulePortPair.getVoyageNumber());
    }

    /**
     * Test of getDestinationPortUnCode method, of class SchedulePortPair.
     */
    @Test
    public void testGetDestinationPortUnCodeNull() {
        System.out.println("testGetDestinationPortUnCodeNull");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        Assert.assertNull(schedulePortPair.getDestinationPortUnCode());
    }

    /**
     * Test of setDestinationPortUnCode method, of class SchedulePortPair.
     */
    @Test
    public void testSetDestinationPortUnCodeSuccess() {
        System.out.println("testSetDestinationPortUnCodeSuccess");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setDestinationPortUnCode("USFLL");
        Assert.assertEquals("USFLL", schedulePortPair.getDestinationPortUnCode());
    }

    /**
     * Test of getLoadPortUnCode method, of class SchedulePortPair.
     */
    @Test
    public void testGetLoadPortUnCodeNull() {
        System.out.println("testGetLoadPortUnCodeNull");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        Assert.assertNull(schedulePortPair.getLoadPortUnCode());
    }

    /**
     * Test of setLoadPortUnCode method, of class SchedulePortPair.
     */
    @Test
    public void testSetLoadPortUnCodeSuccess() {
        System.out.println("testSetLoadPortUnCodeSuccess");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        schedulePortPair.setLoadPortUnCode("USNYC");
        Assert.assertEquals("USNYC", schedulePortPair.getLoadPortUnCode());
    }

    /**
     * Test of getDepartureDate method, of class SchedulePortPair.
     */
    @Test
    public void testGetDepartureDateNull() {
        System.out.println("testGetDepartureDateNull");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        Assert.assertNull(schedulePortPair.getDepartureDate());
    }

    /**
     * Test of setDepartureDate method, of class SchedulePortPair.
     */
    @Test
    public void testSetDepartureDateSuccess() {
        System.out.println("testSetDepartureDateSuccess");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        LocalDateTime currentTime = LocalDateTime.now();
        schedulePortPair.setDepartureDate(currentTime);
        Assert.assertEquals(currentTime, schedulePortPair.getDepartureDate());
    }

    /**
     * Test of getArrivalDate method, of class SchedulePortPair.
     */
    @Test
    public void testGetArrivalDateNull() {
        System.out.println("testGetArrivalDateNull");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        Assert.assertNull(schedulePortPair.getArrivalDate());
    }

    /**
     * Test of setArrivalDate method, of class SchedulePortPair.
     */
    @Test
    public void testSetArrivalDateSuccess() {
        System.out.println("testSetArrivalDateSuccess");
        SchedulePortPair schedulePortPair = new SchedulePortPair();
        LocalDateTime currentTime = LocalDateTime.now();
        schedulePortPair.setArrivalDate(currentTime);
        Assert.assertEquals(currentTime, schedulePortPair.getArrivalDate());
    }
}
