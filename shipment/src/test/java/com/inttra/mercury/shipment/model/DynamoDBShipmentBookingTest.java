package com.inttra.mercury.shipment.model;

import java.util.ArrayList;
import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class DynamoDBShipmentBookingTest {

    public DynamoDBShipmentBookingTest() {
    }

    /**
     * Test of getHashKey method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetHashKey() {
        System.out.println("testGetHashKey");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getHashKey().equals("||"));
    }

    /**
     * Test of setHashKey method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetHashKey() {
        System.out.println("testSetHashKey");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setHashKey("part1|part2|part3");
        Assert.assertTrue(instance.getHashKey().equals("part1|part2|part3"));
    }

    /**
     * Test of getInttraCompanyIdBillOfLadingKey method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetInttraCompanyIdBillOfLadingKey() {
        System.out.println("testGetInttraCompanyIdBillOfLadingKey");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getInttraCompanyIdBillOfLadingKey().equals("|"));
    }

    /**
     * Test of setInttraCompanyIdBillOfLadingKey method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetInttraCompanyIdBillOfLadingKey() {
        System.out.println("testSetInttraCompanyIdBillOfLadingKey");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setInttraCompanyIdBillOfLadingKey("inttraCompanyId|BillOfLadingKey");
        Assert.assertTrue(instance.getInttraCompanyIdBillOfLadingKey().equals("inttraCompanyId|BillOfLadingKey"));
    }

    /**
     * Test of getInttraCompanyId method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetInttraCompanyId() {
        System.out.println("testGetInttraCompanyId");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getInttraCompanyId() == null);
    }

    /**
     * Test of setInttraCompanyId method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetInttraCompanyId() {
        System.out.println("testSetInttraCompanyId");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setInttraCompanyId("inttraCompanyId");
        Assert.assertTrue(instance.getInttraCompanyId().equals("inttraCompanyId"));
    }

    /**
     * Test of getBillOfLading method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetBillOfLading() {
        System.out.println("testGetBillOfLading");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getBillOfLading() == null);
    }

    /**
     * Test of setBillOfLading method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetBillOfLading() {
        System.out.println("testSetBillOfLading");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setBillOfLading("billOflading");
        Assert.assertTrue(instance.getBillOfLading().equals("billOflading"));
    }

    /**
     * Test of getBookingId method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetBookingId() {
        System.out.println("testGetBookingId");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getBookingId() == null);
    }

    /**
     * Test of setBookingId method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetBookingId() {
        System.out.println("testSetBookingId");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setBookingId("bookingId");
        Assert.assertTrue(instance.getBookingId().equals("bookingId"));
    }

    /**
     * Test of getCargos method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetCargos() {
        System.out.println("testGetCargos");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getCargos() == null);
    }

    /**
     * Test of setCargos method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetCargos() {
        System.out.println("testSetCargos");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setCargos(new ArrayList<>());
        Assert.assertTrue(instance.getCargos().isEmpty());
    }

    /**
     * Test of getContainers method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetContainers() {
        System.out.println("testGetContainers");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getContainers() == null);
    }

    /**
     * Test of setContainers method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetContainers() {
        System.out.println("testSetContainers");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setContainers(new ArrayList<>());
        Assert.assertTrue(instance.getContainers().isEmpty());
    }

    /**
     * Test of getLegs method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetLegs() {
        System.out.println("testGetLegs");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getLegs() == null);
    }

    /**
     * Test of setLegs method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetLegs() {
        System.out.println("testSetLegs");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setLegs(new ArrayList<>());
        Assert.assertTrue(instance.getLegs().isEmpty());
    }

    /**
     * Test of getCarrierName method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetCarrierName() {
        System.out.println("testGetCarrierName");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getCarrierName() == null);
    }

    /**
     * Test of setCarrierName method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetCarrierName() {
        System.out.println("testSetCarrierName");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setCarrierName("carrierName");
        Assert.assertTrue(instance.getCarrierName().equals("carrierName"));
    }

    /**
     * Test of getCurrentStatus method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetCurrentStatus() {
        System.out.println("testGetCurrentStatus");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getCurrentStatus() == null);
    }

    /**
     * Test of setCurrentStatus method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetCurrentStatus() {
        System.out.println("testSetCurrentStatus");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setCurrentStatus("currentStatus");
        Assert.assertTrue(instance.getCurrentStatus().equals("currentStatus"));
    }

    /**
     * Test of getCreationDate method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetCreationDate() {
        System.out.println("testGetCreationDate");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getCreationDate() == null);
    }

    /**
     * Test of setCreationDate method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetCreationDate() {
        System.out.println("testSetCreationDate");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setCreationDate("creationDate");
        Assert.assertTrue(instance.getCreationDate().equals("creationDate"));
    }

    /**
     * Test of getMoveType method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetMoveType() {
        System.out.println("testGetMoveType");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getMoveType() == null);
    }

    /**
     * Test of setMoveType method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetMoveType() {
        System.out.println("testSetMoveType");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setMoveType("moveType");
        Assert.assertTrue(instance.getMoveType().equals("moveType"));
    }

    /**
     * Test of getOcbnNumber method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetOcbnNumber() {
        System.out.println("testGetOcbnNumber");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getOcbnNumber() == null);
    }

    /**
     * Test of setOcbnNumber method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetOcbnNumber() {
        System.out.println("testSetOcbnNumber");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setOcbnNumber("ocbnNumber");
        Assert.assertTrue(instance.getOcbnNumber().equals("ocbnNumber"));
    }

    /**
     * Test of getSource method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetSource() {
        System.out.println("testGetSource");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getSource() == null);
    }

    /**
     * Test of setSource method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetSource() {
        System.out.println("testSetSource");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setSource("source");
        Assert.assertTrue(instance.getSource().equals("source"));
    }

    /**
     * Test of getVersionDate method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testGetVersionDate() {
        System.out.println("testGetVersionDate");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        Assert.assertTrue(instance.getVersionDate() == null);
    }

    /**
     * Test of setVersionDate method, of class DynamoDBShipmentBooking.
     */
    @Test
    public void testSetVersionDate() {
        System.out.println("testSetVersionDate");
        DynamoDBShipmentBooking instance = new DynamoDBShipmentBooking();
        instance.setVersionDate("versionDate");
        Assert.assertTrue(instance.getVersionDate().equals("versionDate"));
    }

}
