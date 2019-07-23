package com.inttra.mercury.oceanschedules.resources;

import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.service.CarrierApiBuilderService;
import com.inttra.mercury.oceanschedules.service.EnrichmentService;
import com.inttra.mercury.oceanschedules.service.InttraScheduleCollector;
import com.inttra.mercury.oceanschedules.service.ScheduleService;
import com.inttra.mercury.oceanschedules.service.TranslatorService;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.UserSearchRequestValidator;
import junit.framework.Assert;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;

/**
 * Unit tests for the ScheduleResource class
 * 
 */
@RunWith(JMockit.class)
public class ScheduleResourceTest {
    
    private ScheduleResource scheduleResource;
    
    private ScheduleResourceMockUp scheduleResourceMockUp;
    
    @Mocked
    private OceanSchedulesRestExchangeService restExchangeService;
    
    @Mocked
    private CarrierApiBuilderService apiBuilderService;
    
    @Mocked
    private ServiceLocator serviceLocator;
    
    @Mocked
    private TranslatorService translatorService;
    
    @Mocked
    private EnrichmentService enrichmentService;
    
    @Mocked
    private UriInfo uriInfo;

    @Mocked
    private GeographyClient geographyClient;

    @Mocked
    private UserSearchRequestValidator userSearchRequestValidator;

    @Mocked
    private InttraScheduleCollector inttraScheduleCollector;

    public ScheduleResourceTest() {
    }
    
    @Before
    public void setUp() {
        scheduleResourceMockUp = new ScheduleResourceMockUp();
        scheduleResource = new ScheduleResource(new ScheduleService(restExchangeService, apiBuilderService, serviceLocator, translatorService, enrichmentService, geographyClient, userSearchRequestValidator, inttraScheduleCollector));
    }
    
    /**
     * Test of getSchedules method, of class ScheduleResource.
     * test null response
     */
    @Test
    public void testGetSchedulesNullResponse() {
        System.out.println("testGetSchedulesNullResponse");
        scheduleResourceMockUp.initializeGetSchedulesNullServiceResponseMockUp(uriInfo);
        Response scheduleResponse = scheduleResource.getSchedules(uriInfo, null);
        Assert.assertEquals("Expected 200 on successful response", 200, scheduleResponse.getStatus());
    }
    
    /**
     * Test of getSchedules method, of class ScheduleResource.
     * test null response exception with null filter map
     */
    @Test
    public void testGetSchedulesNullResponseNullFilterMap() {
        System.out.println("testGetSchedulesNullResponse");
        scheduleResourceMockUp.initializeGetSchedulesNullServiceFilterMapNullResponseMockUp(uriInfo);
        int errorCode = 999999999;
        try {
            scheduleResource.getSchedules(null, null);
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
        scheduleResourceMockUp.initializeGetSchedulesSuccessMockUp(uriInfo);
        Response scheduleResponse = scheduleResource.getSchedules(uriInfo, null);
        Assert.assertEquals("Expected 200 on successful response", 200, scheduleResponse.getStatus());
    }
    
    /**
     * Test of getSchedules method, of class ScheduleResource.
     * test success response entity
     */
    @Ignore
    @Test
    public void testGetSchedulesSuccessResponseEntity() {
        System.out.println("testGetSchedulesSuccessResponseEntity");
        scheduleResourceMockUp.initializeGetSchedulesSuccessMockUp(uriInfo);
        Response scheduleResponse = scheduleResource.getSchedules(uriInfo, null);
        Assert.assertEquals("Schedule object does not match response schedule object", scheduleResourceMockUp.getSchedules(), scheduleResponse.getEntity());
    }
    
    /**
     * Test of getSchedules method, of class ScheduleResource.
     * test exception response entity
     */
    @Test(expected = MercuryUuidException.class)
    public void testGetSchedulesExceptionResponse() throws MercuryUuidException {
        System.out.println("testGetSchedulesExceptionResponse");
        scheduleResourceMockUp.initializeGetSchedulesServiceExceptionMockUp(uriInfo);
        scheduleResource.getSchedules(uriInfo, null);
    }
}
