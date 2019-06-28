package com.inttra.mercury.oceanschedules.resources;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import junit.framework.Assert;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.core.Response;
import java.util.ArrayList;


/**
 * Unit tests for the TestCarrierResource class
 * 
 */
@RunWith(JMockit.class)
public class SubscribedCarrierResourceTest {

    private final static ObjectMapper objectMapper = new ObjectMapper();
    private SubscribedCarrierResource subscribedCarrierResource;

    @Mocked
    private ServiceLocator serviceLocator;

    @Mocked
    private NetworkParticipantClient networkParticipantClient;


    public SubscribedCarrierResourceTest() {
    }


    /**
     * Positive Test
     * - Carrier are configured
     * - Carrier List can be retrieved from Network Services
     * Expecting list of configured carriers (List of Carrier Data)
     */
    @Test
    public void testValidRequest() {
        subscribedCarrierResource = new SubscribedCarrierResource(serviceLocator, networkParticipantClient);
        Response response = subscribedCarrierResource.get();
        ArrayList<String> root = (ArrayList<String> )response.getEntity();
        Assert.assertEquals("Expected 200 on successful response", 200, response.getStatus());
        Assert.assertNotNull("Response is not null", root);
    }

    /**
     * Null Service Locator
     * Expecting an exception to be thrown
     */
    @Test
    public void missingServiceLocator() {
        subscribedCarrierResource = new SubscribedCarrierResource(null, networkParticipantClient);
        try {
            Response response = subscribedCarrierResource.get();
            Assert.fail("Expected exception to be thrown!");
        } catch (MercuryOSServiceException e) {
            Assert.assertEquals("Expected RESOURCE_CREATE_EXCEPTION", MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION.getErrorCode(), e.getErrorCode());
        }
    }

    /**
     * Null Network Participant Service
     * Expecting an exception to be thrown
     */
    @Test
    public void missingNetworkParticipant() {
        subscribedCarrierResource = new SubscribedCarrierResource(serviceLocator, null);
        try {
            Response response = subscribedCarrierResource.get();
            Assert.fail("Expected exception to be thrown!");
        } catch (MercuryOSServiceException e) {
            Assert.assertEquals("Expected RESOURCE_CREATE_EXCEPTION", MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_CREATE_EXCEPTION.getErrorCode(), e.getErrorCode());
        }
    }

}
