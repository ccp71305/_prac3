package com.inttra.mercury.oceanschedules.process.outbound.preference;

import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the PortCombination class
 *
 */
@RunWith(JMockit.class)
public class PortCombinationTest {

    public PortCombinationTest() {
    }

    /**
     * Test of getLoadPortUnloc method, of class PortCombination.
     * null load port unloc
     */
    @Test
    public void testGetLoadPortUnlocNull() {
        System.out.println("testGetLoadPortUnlocNull");
        PortCombination portCombination = new PortCombination();
        String result = portCombination.getLoadPortUnloc();
        Assert.assertEquals(null, result);
    }

    /**
     * Test of setLoadPortUnloc method, of class PortCombination.
     * null load port unloc
     */
    @Test
    public void testSetLoadPortUnlocNull() {
        System.out.println("testSetLoadPortUnlocNull");
        PortCombination portCombination = new PortCombination();
        portCombination.setLoadPortUnloc(null);
        Assert.assertEquals(null, portCombination.getLoadPortUnloc());
    }

    /**
     * Test of getDestinationPortUnloc method, of class PortCombination.
     * null destination port unloc
     */
    @Test
    public void testGetDestinationPortUnlocNull() {
        System.out.println("testGetDestinationPortUnlocNull");
        PortCombination portCombination = new PortCombination();
        String result = portCombination.getDestinationPortUnloc();
        Assert.assertEquals(null, result);
    }

    /**
     * Test of setDestinationPortUnloc method, of class PortCombination.
     * null destination port unloc
     */
    @Test
    public void testSetDestinationPortUnlocNull() {
        System.out.println("testSetDestinationPortUnlocNull");
        PortCombination portCombination = new PortCombination();
        portCombination.setLoadPortUnloc(null);
        Assert.assertEquals(null, portCombination.getDestinationPortUnloc());
    }

    /**
     * Test of getLoadPortUnloc method, of class PortCombination.
     * unmodified load port unloc
     */
    @Test
    public void testGetLoadPortUnlocUnmodified() {
        System.out.println("testGetLoadPortUnlocUnmodified");
        PortCombination portCombination = new PortCombination("myScac", "myLoadPort", "myDestinationPort");
        String result = portCombination.getLoadPortUnloc();
        Assert.assertEquals("myLoadPort", result);
    }

    /**
     * Test of setLoadPortUnloc method, of class PortCombination.
     * unmodified load port unloc
     */
    @Test
    public void testSetLoadPortUnlocUnmodified() {
        System.out.println("testSetLoadPortUnlocUnmodified");
        PortCombination portCombination = new PortCombination();
        portCombination.setLoadPortUnloc("myLoadPort");
        Assert.assertEquals("myLoadPort", portCombination.getLoadPortUnloc());
    }

    /**
     * Test of getDestinationPortUnloc method, of class PortCombination.
     * unmodified destination port unloc
     */
    @Test
    public void testGetDestinationPortUnlocUnmodified() {
        System.out.println("testGetDestinationPortUnlocUnmodified");
        PortCombination portCombination = new PortCombination("myScac", "myLoadPort", "myDestinationPort");
        String result = portCombination.getDestinationPortUnloc();
        Assert.assertEquals("myDestinationPort", result);
    }

    /**
     * Test of setDestinationPortUnloc method, of class PortCombination.
     * unmodified destination port unloc
     */
    @Test
    public void testSetDestinationPortUnlocUnmodified() {
        System.out.println("testSetDestinationPortUnlocUnmodified");
        PortCombination portCombination = new PortCombination();
        portCombination.setDestinationPortUnloc("myDestinationPort");
        Assert.assertEquals("myDestinationPort", portCombination.getDestinationPortUnloc());
    }
}
