package com.inttra.mercury.shipment.rto;

import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the SiLocationDetail class
 *
 */
@RunWith(JMockit.class)
public class SiLocationDetailTest {

    public SiLocationDetailTest() {
    }

    /**
     * Test of getUnlocode method, of class SiLocationDetail.
     */
    @Test
    public void testGetUnlocode() {
        System.out.println("testGetUnlocode");
        SiLocationDetail instance = new SiLocationDetail();
        Assert.assertTrue(instance.getUnlocode() == null);
    }

    /**
     * Test of setUnlocode method, of class SiLocationDetail.
     */
    @Test
    public void testSetUnlocode() {
        System.out.println("testSetUnlocode");
        SiLocationDetail instance = new SiLocationDetail();
        instance.setUnlocode("unloc");
        Assert.assertTrue(instance.getUnlocode().equals("unloc"));
    }

    /**
     * Test of getCityName method, of class SiLocationDetail.
     */
    @Test
    public void testGetCityName() {
        System.out.println("testGetCityName");
        SiLocationDetail instance = new SiLocationDetail();
        Assert.assertTrue(instance.getCityName() == null);
    }

    /**
     * Test of setCityName method, of class SiLocationDetail.
     */
    @Test
    public void testSetCityName() {
        System.out.println("testSetCityName");
        SiLocationDetail instance = new SiLocationDetail();
        instance.setCityName("cityName");
        Assert.assertTrue(instance.getCityName().equals("cityName"));
    }

    /**
     * Test of getCountryName method, of class SiLocationDetail.
     */
    @Test
    public void testGetCountryName() {
        System.out.println("testGetCountryName");
        SiLocationDetail instance = new SiLocationDetail();
        Assert.assertTrue(instance.getCountryName() == null);
    }

    /**
     * Test of setCountryName method, of class SiLocationDetail.
     */
    @Test
    public void testSetCountryName() {
        System.out.println("testSetCountryName");
        SiLocationDetail instance = new SiLocationDetail();
        instance.setCountryName("countryName");
        Assert.assertTrue(instance.getCountryName().equals("countryName"));
    }

}
