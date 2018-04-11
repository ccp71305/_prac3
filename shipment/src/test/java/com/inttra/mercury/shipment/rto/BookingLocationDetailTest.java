package com.inttra.mercury.shipment.rto;

import java.time.ZonedDateTime;
import junit.framework.Assert;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class BookingLocationDetail class
 *
 */
@RunWith(JMockit.class)
public class BookingLocationDetailTest {

    public BookingLocationDetailTest() {
    }

    /**
     * Test of getUnlocode method, of class BookingLocationDetail.
     */
    @Test
    public void testGetUnlocode() {
        System.out.println("testGetUnlocode");
        BookingLocationDetail instance = new BookingLocationDetail();
        Assert.assertTrue(instance.getUnlocode() == null);
    }

    /**
     * Test of setUnlocode method, of class BookingLocationDetail.
     */
    @Test
    public void testSetUnlocode() {
        System.out.println("testSetUnlocode");
        BookingLocationDetail instance = new BookingLocationDetail();
        instance.setUnlocode("unloc");
        Assert.assertTrue(instance.getUnlocode().equals("unloc"));
    }

    /**
     * Test of getCityName method, of class BookingLocationDetail.
     */
    @Test
    public void testGetCityName() {
        System.out.println("testGetCityName");
        BookingLocationDetail instance = new BookingLocationDetail();
        Assert.assertTrue(instance.getCityName() == null);
    }

    /**
     * Test of setCityName method, of class BookingLocationDetail.
     */
    @Test
    public void testSetCityName() {
        System.out.println("testSetCityName");
        BookingLocationDetail instance = new BookingLocationDetail();
        instance.setCityName("cityName");
        Assert.assertTrue(instance.getCityName().equals("cityName"));
    }

    /**
     * Test of getCountryName method, of class BookingLocationDetail.
     */
    @Test
    public void testGetCountryName() {
        System.out.println("testGetCountryName");
        BookingLocationDetail instance = new BookingLocationDetail();
        Assert.assertTrue(instance.getCountryName() == null);
    }

    /**
     * Test of setCountryName method, of class BookingLocationDetail.
     */
    @Test
    public void testSetCountryName() {
        System.out.println("testSetCountryName");
        BookingLocationDetail instance = new BookingLocationDetail();
        instance.setCountryName("countryName");
        Assert.assertTrue(instance.getCountryName().equals("countryName"));
    }

    /**
     * Test of getEstimatedTime method, of class BookingLocationDetail.
     */
    @Test
    public void testGetEstimatedTime() {
        System.out.println("testGetEstimatedTime");
        BookingLocationDetail instance = new BookingLocationDetail();
        Assert.assertTrue(instance.getEstimatedTime() == null);
    }

    /**
     * Test of setEstimatedTime method, of class BookingLocationDetail.
     */
    @Test
    public void testSetEstimatedTime() {
        System.out.println("testSetEstimatedTime");
        ZonedDateTime currentTime = ZonedDateTime.now();
        BookingLocationDetail instance = new BookingLocationDetail();
        instance.setEstimatedTime(currentTime);
        Assert.assertTrue(instance.getEstimatedTime().equals(currentTime));
    }

}
