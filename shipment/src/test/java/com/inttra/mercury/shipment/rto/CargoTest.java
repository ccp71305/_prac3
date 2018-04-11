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
        System.out.println("getPackageCount");
        Cargo instance = new Cargo();
        Assert.assertTrue(instance.getPackageCount() == null);
    }

    /**
     * Test of setPackageCount method, of class Cargo.
     */
    @Test
    public void testSetPackageCount() {
        System.out.println("setPackageCount");
        Cargo instance = new Cargo();
        instance.setPackageCount(1);
        Assert.assertTrue(instance.getPackageCount() == 1);
    }

    /**
     * Test of getPackageType method, of class Cargo.
     */
    @Test
    public void testGetPackageType() {
        System.out.println("getPackageType");
        Cargo instance = new Cargo();
        Assert.assertTrue(instance.getPackageType() == null);
    }

    /**
     * Test of setPackageType method, of class Cargo.
     */
    @Test
    public void testSetPackageType() {
        System.out.println("setPackageType");
        Cargo instance = new Cargo();
        instance.setPackageType("packageType");
        Assert.assertTrue(instance.getPackageType().equals("packageType"));
    }

    /**
     * Test of getDescription method, of class Cargo.
     */
    @Test
    public void testGetDescription() {
        System.out.println("getDescription");
        Cargo instance = new Cargo();
        Assert.assertTrue(instance.getDescription() == null);
    }

    /**
     * Test of setDescription method, of class Cargo.
     */
    @Test
    public void testSetDescription() {
        System.out.println("setDescription");
        Cargo instance = new Cargo();
        instance.setDescription("packageType");
        Assert.assertTrue(instance.getDescription().equals("packageType"));
    }

}
