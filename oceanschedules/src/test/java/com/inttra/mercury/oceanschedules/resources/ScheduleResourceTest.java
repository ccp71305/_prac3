package com.inttra.mercury.oceanschedules.resources;

import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.service.ScheduleSearchService;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import javax.ws.rs.core.UriInfo;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * Unit tests for the ScheduleResource class
 * 
 */
@RunWith(JMockit.class)
public class ScheduleResourceTest {
    
    private ScheduleResource scheduleResource;

    @Mocked
    private ScheduleSearchService scheduleSearchService;

    @Mocked
    private UriInfo uriInfo;

    @Mocked
    private SecurityContext securityContext;

    @Before
    public void setUp() {
        scheduleResource = new ScheduleResource(scheduleSearchService);
    }
    
    /**
     * Test empty response from scheduleSearchService
     */
    @Test
    public void testGetSchedulesEmptyResponse() {
        new Expectations() {{
            scheduleSearchService.getSchedules((MultivaluedMap<String, String>) any);
            result = Collections.emptyList();
        }};

        Response scheduleResponse = scheduleResource.getSchedules(uriInfo, securityContext);
        assertEquals("Expected 200 on successful response", 200, scheduleResponse.getStatus());
        List<InttraSchedule> schedules = (List<InttraSchedule>)scheduleResponse.getEntity();
        assertEquals("Expected No results", 0, schedules.size());
    }

    /**
     * Test Exception from scheduleSearchService
     */
    @Test(expected = MercuryUuidException.class)
    public void testExceptionFromGetSchedules() {
        int errorCode = 999999999;
        String errorMessage = "mocked error";
        new Expectations() {{
            scheduleSearchService.getSchedules((MultivaluedMap<String, String>) any);
            result = new MercuryUuidException(errorCode, errorMessage);
        }};

        Response scheduleResponse = scheduleResource.getSchedules(uriInfo, securityContext);
        fail("Should not have reached this point");
    }


    /**
     * Test of valid return value from getSchedules method
     */
    @Test
    public void testGetSchedulesSuccessResponseCode() {
        new Expectations() {{
            scheduleSearchService.getSchedules((MultivaluedMap<String, String>) any);
            result = Arrays.asList(new InttraSchedule(), new InttraSchedule());
        }};

        Response scheduleResponse = scheduleResource.getSchedules(uriInfo, securityContext);
        assertEquals("Expected 200 on successful response", 200, scheduleResponse.getStatus());
        List<InttraSchedule> schedules = (List<InttraSchedule>)scheduleResponse.getEntity();
        assertEquals("Expected two results", 2, schedules.size());
    }

    /**
     * Test of missing required query parameter
     */
    @Test(expected = MercuryOSRequestException.class)
    public void invalidQueryParameter() {
        new Expectations() {{
            scheduleSearchService.getSchedules((MultivaluedMap<String, String>) any);
            result = new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
        }};

        Response scheduleResponse = scheduleResource.getSchedules(uriInfo, securityContext);
        fail("Should not have reached this point");
    }
}
