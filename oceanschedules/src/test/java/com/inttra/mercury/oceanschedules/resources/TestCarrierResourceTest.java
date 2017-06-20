package com.inttra.mercury.oceanschedules.resources;

import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.service.*;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import junit.framework.Assert;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.client.Client;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

/**
 * Unit tests for the TestCarrierResource class
 * 
 */
@RunWith(JMockit.class)
public class TestCarrierResourceTest {

    private TestCarrierResource testCarrierResource;

    @Mocked
    private Client client;


    public TestCarrierResourceTest() {
    }
    
    @Before
    public void setUp() {
        testCarrierResource = new TestCarrierResource();
    }
    
    /**
     * Test of get method, of class TestCarrierResource.
     * Not much to test since method will always respond with a
     * static list of schedules
     */
    @Test
    public void testGetSchedulesNullResponse() {
        Response response = testCarrierResource.get();
        Assert.assertEquals("Expected 200 on successful response", 200, response.getStatus());
    }
    
}
