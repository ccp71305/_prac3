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
public class DynamoDBShipmentSiTest {

    public DynamoDBShipmentSiTest() {
    }

    /**
     * Test of getHashKey method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetHashKey() {
        System.out.println("testGetHashKey");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getHashKey().equals("||"));
    }

    /**
     * Test of setHashKey method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetHashKey() {
        System.out.println("testSetHashKey");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setHashKey("part1|part2|part3");
        Assert.assertTrue(instance.getHashKey().equals("part1|part2|part3"));
    }

    /**
     * Test of getInttraCompanyIdBillOfLadingKey method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetInttraCompanyIdBillOfLadingKey() {
        System.out.println("testGetInttraCompanyIdBillOfLadingKey");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getInttraCompanyIdBillOfLadingKey().equals("|"));
    }

    /**
     * Test of setInttraCompanyIdBillOfLadingKey method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetInttraCompanyIdBillOfLadingKey() {
        System.out.println("testSetInttraCompanyIdBillOfLadingKey");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setInttraCompanyIdBillOfLadingKey("inttraCompanyId|BillOfLadingKey");
        Assert.assertTrue(instance.getInttraCompanyIdBillOfLadingKey().equals("inttraCompanyId|BillOfLadingKey"));
    }

    /**
     * Test of getInttraCompanyId method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetInttraCompanyId() {
        System.out.println("testGetInttraCompanyId");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getInttraCompanyId() == null);
    }

    /**
     * Test of setInttraCompanyId method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetInttraCompanyId() {
        System.out.println("testSetInttraCompanyId");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setInttraCompanyId("inttraCompanyId");
        Assert.assertTrue(instance.getInttraCompanyId().equals("inttraCompanyId"));
    }

    /**
     * Test of getBillOfLading method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetBillOfLading() {
        System.out.println("testGetBillOfLading");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getBillOfLading() == null);
    }

    /**
     * Test of setBillOfLading method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetBillOfLading() {
        System.out.println("testSetBillOfLading");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setBillOfLading("billOfLading");
        Assert.assertTrue(instance.getBillOfLading().equals("billOfLading"));
    }

    /**
     * Test of getSiId method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetSiId() {
        System.out.println("testGetSiId");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getSiId() == null);
    }

    /**
     * Test of setSiId method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetSiId() {
        System.out.println("testSetSiId");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setSiId("siId");
        Assert.assertTrue(instance.getSiId().equals("siId"));
    }

    /**
     * Test of getContainers method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetContainers() {
        System.out.println("testGetContainers");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getContainers() == null);
    }

    /**
     * Test of setContainers method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetContainers() {
        System.out.println("testSetContainers");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setContainers(new ArrayList<>());
        Assert.assertTrue(instance.getContainers().isEmpty());
    }

    /**
     * Test of getLegs method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetLegs() {
        System.out.println("testGetLegs");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getLegs() == null);
    }

    /**
     * Test of setLegs method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetLegs() {
        System.out.println("testSetLegs");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setLegs(new ArrayList<>());
        Assert.assertTrue(instance.getLegs().isEmpty());
    }

    /**
     * Test of getCarrierName method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetCarrierName() {
        System.out.println("testGetCarrierName");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getCarrierName() == null);
    }

    /**
     * Test of setCarrierName method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetCarrierName() {
        System.out.println("testSetCarrierName");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setCarrierName("carrierName");
        Assert.assertTrue(instance.getCarrierName().equals("carrierName"));
    }

    /**
     * Test of getCurrentStatus method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetCurrentStatus() {
        System.out.println("testGetCurrentStatus");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getCurrentStatus() == null);
    }

    /**
     * Test of setCurrentStatus method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetCurrentStatus() {
        System.out.println("testSetCurrentStatus");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setCurrentStatus("currentStatus");
        Assert.assertTrue(instance.getCurrentStatus().equals("currentStatus"));
    }

    /**
     * Test of getCreationDate method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetCreationDate() {
        System.out.println("testGetCreationDate");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getCreationDate() == null);
    }

    /**
     * Test of setCreationDate method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetCreationDate() {
        System.out.println("testSetCreationDate");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setCreationDate("creationDate");
        Assert.assertTrue(instance.getCreationDate().equals("creationDate"));
    }

    /**
     * Test of getMoveType method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetMoveType() {
        System.out.println("testGetMoveType");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getMoveType() == null);
    }

    /**
     * Test of setMoveType method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetMoveType() {
        System.out.println("testSetMoveType");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setMoveType("moveType");
        Assert.assertTrue(instance.getMoveType().equals("moveType"));
    }

    /**
     * Test of getOcbnNumber method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetOcbnNumber() {
        System.out.println("testGetOcbnNumber");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getOcbnNumber() == null);
    }

    /**
     * Test of setOcbnNumber method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetOcbnNumber() {
        System.out.println("testSetOcbnNumber");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setOcbnNumber("ocbnNumber");
        Assert.assertTrue(instance.getOcbnNumber().equals("ocbnNumber"));
    }

    /**
     * Test of getSource method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetSource() {
        System.out.println("testGetSource");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getSource() == null);
    }

    /**
     * Test of setSource method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetSource() {
        System.out.println("testSetSource");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setSource("source");
        Assert.assertTrue(instance.getSource().equals("source"));
    }

    /**
     * Test of getVersionDate method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testGetVersionDate() {
        System.out.println("testGetVersionDate");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        Assert.assertTrue(instance.getVersionDate() == null);
    }

    /**
     * Test of setVersionDate method, of class DynamoDBShipmentSi.
     */
    @Test
    public void testSetVersionDate() {
        System.out.println("testSetVersionDate");
        DynamoDBShipmentSi instance = new DynamoDBShipmentSi();
        instance.setVersionDate("versionDate");
        Assert.assertTrue(instance.getVersionDate().equals("versionDate"));
    }

}
