package com.inttra.mercury.oceanschedules.resources;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.TestCarrierService;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import junit.framework.Assert;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.client.Client;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;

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

    @Before
    public void setUp() {
        //subscribedCarrierResource = new SubscribedCarrierResource(serviceLocator, networkParticipantClient);
        subscribedCarrierResource = new SubscribedCarrierResource(null, null);
    }

    /**
     * Positive Test
     * - Carrier are configured
     * - Carrier List can be retrieved from Network Services
     * Expecting list of configured carriers (List of Carrier Data)
     */
    @Test
    public void testValidRequest() {
        Response response = subscribedCarrierResource.get();
        ArrayList<String> root = (ArrayList<String> )response.getEntity();
        Assert.assertEquals("Expected 200 on successful response", 200, response.getStatus());
        Assert.assertNotNull("Response is not null", root);
    }
}
