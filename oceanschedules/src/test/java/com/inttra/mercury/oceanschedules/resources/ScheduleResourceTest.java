package com.inttra.mercury.oceanschedules.resources;

import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.rto.ScheduleRTO;
import com.inttra.mercury.oceanschedules.service.ScheduleService;
import java.util.ArrayList;
import java.util.List;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import junit.framework.Assert;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Unit tests for the ScheduleResource class
 * 
 */
@RunWith(JMockit.class)
public class ScheduleResourceTest {
    
    private ScheduleResource scheduleResource;
    
    @Mocked 
    private ScheduleService scheduleServiceMock;
    
    @Mocked 
    private UriInfo uriInfo;
    
    List<ScheduleRTO> schedules;
    
    public ScheduleResourceTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
        scheduleResource = new ScheduleResource(scheduleServiceMock);
        schedules = new ArrayList<>();
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of getSchedules method, of class ScheduleResource.
     * test success response with null filter map
     */
    @Test
    public void testGetSchedulesSuccessNullFilterMapInfo() {
        System.out.println("testGetSchedulesSuccessNullFilterMapInfo");
        schedules.add(new ScheduleRTO());
        new Expectations() {{
            scheduleServiceMock.getSchedules(null);
            result = schedules;
        }};
        Response scheduleResponse = scheduleResource.getSchedules(null);
        Assert.assertEquals("Expected 200 on successful response", 200, scheduleResponse.getStatus());
    }
    
    /**
     * Test of getSchedules method, of class ScheduleResource.
     * test null response exception
     */
    @Test
    public void testGetSchedulesNullResponse() {
        System.out.println("testGetSchedulesNullResponse");
        new Expectations() {{
            scheduleServiceMock.getSchedules(uriInfo.getQueryParameters());
            result = null;
        }};
        int errorCode = 999999999;
        try {
            scheduleResource.getSchedules(uriInfo);
        } catch(MercuryUuidException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected RESOURCE_FETCH_EXCEPTION", MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION.getErrorCode(), errorCode);
    }
    
    /**
     * Test of getSchedules method, of class ScheduleResource.
     * test null response exception with null filter map
     */
    @Test
    public void testGetSchedulesNullResponseNullFilterMap() {
        System.out.println("testGetSchedulesNullResponse");
        new Expectations() {{
            scheduleServiceMock.getSchedules(null);
            result = null;
        }};
        int errorCode = 999999999;
        try {
            scheduleResource.getSchedules(null);
        } catch(MercuryUuidException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected RESOURCE_FETCH_EXCEPTION", MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION.getErrorCode(), errorCode);
    }
    
    /**
     * Test of getSchedules method, of class ScheduleResource.
     * test success response code
     */
    @Test
    public void testGetSchedulesSuccessResponseCode() {
        System.out.println("testGetSchedulesSuccessResponseCode");
        schedules.add(new ScheduleRTO());
        new Expectations() {{
            scheduleServiceMock.getSchedules(uriInfo.getQueryParameters());
            result = schedules;
        }};
        Response scheduleResponse = scheduleResource.getSchedules(uriInfo);
        Assert.assertEquals("Expected 200 on successful response", 200, scheduleResponse.getStatus());
    }
    
    /**
     * Test of getSchedules method, of class ScheduleResource.
     * test success response entity
     */
    @Test
    public void testGetSchedulesSuccessResponseEntity() {
        System.out.println("testGetSchedulesSuccessResponseEntity");
        ScheduleRTO scheduleRTO = new ScheduleRTO();
        scheduleRTO.setScac("100");
        schedules.add(scheduleRTO);
        new Expectations() {{
            scheduleServiceMock.getSchedules(uriInfo.getQueryParameters());
            result = schedules;
        }};
        Response scheduleResponse = scheduleResource.getSchedules(uriInfo);
        Assert.assertEquals("Schedule object does not match response schedule object", schedules, scheduleResponse.getEntity());
    }
    
    /**
     * Test of getSchedules method, of class ScheduleResource.
     * test success response entity with null filter map
     */
    @Test
    public void testGetSchedulesSuccessResponseEntityNullFilterMap() {
        System.out.println("testGetSchedulesSuccessResponseEntityNullFilterMap");
        ScheduleRTO scheduleRTO = new ScheduleRTO();
        scheduleRTO.setScac("100");
        schedules.add(scheduleRTO);
        new Expectations() {{
            scheduleServiceMock.getSchedules(null);
            result = schedules;
        }};
        Response scheduleResponse = scheduleResource.getSchedules(null);
        Assert.assertEquals("Schedule object does not match response schedule object", schedules, scheduleResponse.getEntity());
    }
    
    /**
     * Test of getSchedules method, of class ScheduleResource.
     * test exception response entity
     */
    @Test(expected = MercuryUuidException.class)
    public void testGetSchedulesExceptionResponse() throws MercuryUuidException {
        System.out.println("testGetSchedulesExceptionResponse");
        ScheduleRTO scheduleRTO = new ScheduleRTO();
        scheduleRTO.setScac("100");
        schedules.add(scheduleRTO);
        new Expectations() {{
            scheduleServiceMock.getSchedules(uriInfo.getQueryParameters());
            result = new MercuryUuidException();
        }};
        scheduleResource.getSchedules(uriInfo);
    }
    
    /**
     * Test of getSchedules method, of class ScheduleResource.
     * test exception response entity
     */
    @Test(expected = MercuryUuidException.class)
    public void testGetSchedulesExceptionResponseNullFilterMap() throws MercuryUuidException {
        System.out.println("testGetSchedulesExceptionResponseNullFilterMap");
        ScheduleRTO scheduleRTO = new ScheduleRTO();
        scheduleRTO.setScac("100");
        schedules.add(scheduleRTO);
        new Expectations() {{
            scheduleServiceMock.getSchedules(null);
            result = new MercuryUuidException();
        }};
        scheduleResource.getSchedules(null);
    }
}
