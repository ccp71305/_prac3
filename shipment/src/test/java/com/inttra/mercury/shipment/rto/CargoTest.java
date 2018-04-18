package com.inttra.mercury.shipment.rto;

import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the Cargo class
 *
 */
@RunWith(JMockit.class)
public class CargoTest {

    public CargoTest() {
    }

    /**
     * Test of getPackageCount method, of class Cargo.
     */
    @Test
    public void testGetPackageCount() {
        System.out.println("testGetPackageCount");
        Cargo instance = new Cargo();
        Assert.assertTrue(instance.getPackageCount() == null);
    }

    /**
     * Test of setPackageCount method, of class Cargo.
     */
    @Test
    public void testSetPackageCount() {
        System.out.println("testSetPackageCount");
        Cargo instance = new Cargo();
        instance.setPackageCount("1");
        Assert.assertTrue(instance.getPackageCount().equals("1"));
    }

    /**
     * Test of getPackageType method, of class Cargo.
     */
    @Test
    public void testGetPackageType() {
        System.out.println("testGetPackageType");
        Cargo instance = new Cargo();
        Assert.assertTrue(instance.getPackageType() == null);
    }

    /**
     * Test of setPackageType method, of class Cargo.
     */
    @Test
    public void testSetPackageType() {
        System.out.println("testSetPackageType");
        Cargo instance = new Cargo();
        instance.setPackageType("packageType");
        Assert.assertTrue(instance.getPackageType().equals("packageType"));
    }

    /**
     * Test of getDescription method, of class Cargo.
     */
    @Test
    public void testGetDescription() {
        System.out.println("testGetDescription");
        Cargo instance = new Cargo();
        Assert.assertTrue(instance.getDescription() == null);
    }

    /**
     * Test of setDescription method, of class Cargo.
     */
    @Test
    public void testSetDescription() {
        System.out.println("testSetDescription");
        Cargo instance = new Cargo();
        instance.setDescription("packageType");
        Assert.assertTrue(instance.getDescription().equals("packageType"));
    }

}
