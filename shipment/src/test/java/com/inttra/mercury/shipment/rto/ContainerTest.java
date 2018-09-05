package com.inttra.mercury.shipment.rto;

import java.util.ArrayList;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the SiContainer class
 *
 */
@RunWith(JMockit.class)
public class ContainerTest {

    public ContainerTest() {
    }

    /**
     * Test of getContainerNumber method, of class SiContainer.
     */
    @Test
    public void testGetContainerNumber() {
        System.out.println("testGetContainerNumber");
        SiContainer instance = new SiContainer();
        Assert.assertTrue(instance.getContainerNumber() == null);
    }

    /**
     * Test of setContainerNumber method, of class SiContainer.
     */
    @Test
    public void testSetContainerNumber() {
        System.out.println("testSetContainerNumber");
        SiContainer instance = new SiContainer();
        instance.setContainerNumber("1");
        Assert.assertTrue(instance.getContainerNumber().equals("1"));
    }

    /**
     * Test of getContainerProfileCode method, of class SiContainer.
     */
    @Test
    public void testGetContainerProfileCode() {
        System.out.println("testGetContainerProfileCode");
        SiContainer instance = new SiContainer();
        Assert.assertTrue(instance.getContainerProfileCode() == null);
    }

    /**
     * Test of setContainerProfileCode method, of class SiContainer.
     */
    @Test
    public void testSetContainerProfileCode() {
        System.out.println("testSetContainerProfileCode");
        SiContainer instance = new SiContainer();
        instance.setContainerProfileCode("code");
        Assert.assertTrue(instance.getContainerProfileCode().equals("code"));
    }

    /**
     * Test of getCargo method, of class SiContainer.
     */
    @Test
    public void testGetCargo() {
        System.out.println("testGetCargo");
        SiContainer instance = new SiContainer();
        Assert.assertTrue(instance.getCargo() == null);
    }

    /**
     * Test of setCargo method, of class SiContainer.
     */
    @Test
    public void testSetCargo() {
        System.out.println("testSetCargo");
        SiContainer instance = new SiContainer();
        Cargo cargo = new Cargo();
        instance.setCargo(new ArrayList<>());
        Assert.assertTrue(instance.getCargo().isEmpty());
    }

}
