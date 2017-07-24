package com.inttra.mercury.oceanschedules.resources;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.*;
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
import org.junit.Ignore;

import static org.mockito.Mockito.mock;

/**
 * Unit tests for the TestCarrierResource class
 * 
 */
@RunWith(JMockit.class)
public class TestCarrierResourceTest {

    private TestCarrierResource testCarrierResource;
    private TestCarrierService testCarrierService;
    private GeographyClient mockedGeographyClient;
    private final static ObjectMapper objectMapper = new ObjectMapper();

    @Mocked
    private Client client;


    public TestCarrierResourceTest() {
    }
    
    @Before
    public void setUp() {
        mockedGeographyClient = mock(GeographyClient.class);
        testCarrierService = new TestCarrierService(mockedGeographyClient);
        testCarrierResource = new TestCarrierResource(testCarrierService);
    }
    
    /**
     * Null Input - All values null
     * Expecting to get static hard coded result
     */
    @Test
    public void testGetSchedulesAllNullRequest() {
        Response response = testCarrierResource.get(null,null,null,null);
        try {
            JsonNode root = objectMapper.readTree((String)response.getEntity());
            Assert.assertEquals("Expected 200 on successful response", 200, response.getStatus());
            Assert.assertEquals("Expected 5 result", 5, root.size());
            Assert.assertEquals("First orign matched", "SGSIN", root.get(0).get("originUnloc").textValue());
        } catch (IOException e) {
            Assert.fail(e.getMessage());
        }
    }

    /**
     * Null Input - Only Origin has valid value, rest null
     * Expecting to get static hard coded result
     */
    @Test
    public void testGetSchedulesValidOriginOthersNullRequest() {
        Response response = testCarrierResource.get("USNYC",null,null,null);
        try {
            JsonNode root = objectMapper.readTree((String)response.getEntity());
            Assert.assertEquals("Expected 200 on successful response", 200, response.getStatus());
            Assert.assertEquals("Expected 5 result", 5, root.size());
            Assert.assertEquals("First orign matched", "SGSIN", root.get(0).get("originUnloc").textValue());
        } catch (IOException e) {
            Assert.fail(e.getMessage());
        }
    }

    /**
     * Null Input - Only Destination has valid value, rest null
     * Expecting to get static hard coded result
     */
    @Test
    public void testGetSchedulesValidDestinationOthersNullRequest() {
        Response response = testCarrierResource.get(null,"CNSHK",null,null);
        try {
            JsonNode root = objectMapper.readTree((String)response.getEntity());
            Assert.assertEquals("Expected 200 on successful response", 200, response.getStatus());
            Assert.assertEquals("Expected 5 result", 5, root.size());
            Assert.assertEquals("First orign matched", "SGSIN", root.get(0).get("originUnloc").textValue());
        } catch (IOException e) {
            Assert.fail(e.getMessage());
        }
    }

    /**
     * Valid Input - All input params have a valid value
     * Expecting to get 5 results,
     * Origin Port for each schedule should be as provided origin port
     * Destination Port for each schedule should be as provided destination port
     */
    @Test
    @Ignore //TODO:: fix this test is an integration test requiring access to network services
    public void testGetSchedulesAllValidRequest() {
        String origin = "USNYC";
        String destination = "CNSHK";
        String searchDate = "2017-07-01";

        Response response = testCarrierResource.get(origin,destination,searchDate,"By Departure");
        try {
            List<Schedule> schedules = (ArrayList<Schedule>)response.getEntity();
            Assert.assertEquals("Expected 200 on successful response", 200, response.getStatus());
            Assert.assertEquals("Expected 5 result", 5, schedules.size());
            for (Schedule schedule: schedules) {
                Assert.assertEquals("Orign matched", origin, schedule.getOriginUnloc());
            }
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    /**
     * All Input Provided - All input params have a value
     * Origin has an invalid UNLOC code
     * Expecting to get 5 results,
     * Origin UN Location Code for each schedule should be as provided origin port
     * all other origin fields will be null (location name, country, sub division)
     */
    @Test
    @Ignore //TODO:: fix this test is an integration test requiring access to network services
    public void testGetSchedulesInvalidOriginRequest() {
        String origin = "ABCDE";
        String destination = "CNSHK";
        String searchDate = "2017-07-01";

        Response response = testCarrierResource.get(origin,destination,searchDate,"By Departure");
        try {
            List<Schedule> schedules = (ArrayList<Schedule>)response.getEntity();
            Assert.assertEquals("Expected 200 on successful response", 200, response.getStatus());
            Assert.assertEquals("Expected 5 result", 5, schedules.size());
            for (Schedule schedule: schedules) {
                Assert.assertEquals("Orign matched", origin, schedule.getOriginUnloc());
                Assert.assertNull("Orign Location is null", schedule.getOriginCountry());
            }
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }}
