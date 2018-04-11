package com.inttra.mercury.shipment.rto;

import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the Container class
 *
 */
@RunWith(JMockit.class)
public class ContainerTest {

    public ContainerTest() {
    }

    /**
     * Test of getContainerNumber method, of class Container.
     */
    @Test
    public void testGetContainerNumber() {
        System.out.println("testGetContainerNumber");
        Container instance = new Container();
        Assert.assertTrue(instance.getContainerNumber() == null);
    }

    /**
     * Test of setContainerNumber method, of class Container.
     */
    @Test
    public void testSetContainerNumber() {
        System.out.println("testSetContainerNumber");
        Container instance = new Container();
        instance.setContainerNumber(1);
        Assert.assertTrue(instance.getContainerNumber() == 1);
    }

    /**
     * Test of getContainerProfileCode method, of class Container.
     */
    @Test
    public void testGetContainerProfileCode() {
        System.out.println("testGetContainerProfileCode");
        Container instance = new Container();
        Assert.assertTrue(instance.getContainerProfileCode() == null);
    }

    /**
     * Test of setContainerProfileCode method, of class Container.
     */
    @Test
    public void testSetContainerProfileCode() {
        System.out.println("testSetContainerProfileCode");
        Container instance = new Container();
        instance.setContainerProfileCode("code");
        Assert.assertTrue(instance.getContainerProfileCode().equals("code"));
    }

    /**
     * Test of getCargo method, of class Container.
     */
    @Test
    public void testGetCargo() {
        System.out.println("testGetCargo");
        Container instance = new Container();
        Assert.assertTrue(instance.getCargo() == null);
    }

    /**
     * Test of setCargo method, of class Container.
     */
    @Test
    public void testSetCargo() {
        System.out.println("testSetCargo");
        Container instance = new Container();
        Cargo cargo = new Cargo();
        instance.setCargo(cargo);
        Assert.assertTrue(instance.getCargo().equals(cargo));
    }

}
