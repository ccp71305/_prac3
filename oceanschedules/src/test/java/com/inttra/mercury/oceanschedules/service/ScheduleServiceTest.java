package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.restclient.AuthorizationService;
import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.core.MultivaluedMap;
import mockit.Deencapsulation;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Unit tests for the ScheduleService class
 * 
 */
@RunWith(JMockit.class)
public class ScheduleServiceTest {
    
    private ScheduleService scheduleService;
    private ScheduleServiceMockUp scheduleServiceMockUp;
    
    private final Client client;
    
    @Mocked
    private final OceanSchedulesRestExchangeService restExchangeService;
    
    @Mocked
    private final ServiceLocator serviceLocator;
    
    @Mocked
    private final NetworkParticipantClient networkParticipantService;
    
    @Mocked
    private final CarrierApiConfigurationService apiConfigurationService;
    
    @Mocked
    private final AuthorizationService authorizationService;
    
    @Mocked
    private final TranslatorService translatorService;
    
    @Mocked
    private final GeographyClient geoLocationService;
    
    @Mocked
    private final EnrichmentService enrichmentService;
    
    public ScheduleServiceTest() {
        scheduleServiceMockUp = new ScheduleServiceMockUp();
        serviceLocator = new ServiceLocator(scheduleServiceMockUp.getConfig());
        authorizationService = new AuthorizationService(serviceLocator);
        client = ClientBuilder.newClient();
        restExchangeService = new OceanSchedulesRestExchangeService(client, authorizationService);
        networkParticipantService = new NetworkParticipantClient(restExchangeService, serviceLocator);
        apiConfigurationService = new CarrierApiConfigurationService(networkParticipantService, serviceLocator);
        translatorService = new TranslatorService();
        geoLocationService = new GeographyClient(restExchangeService, serviceLocator);
        enrichmentService = new EnrichmentService(geoLocationService);
    }
    
    @Before
    public void setUp() {
        scheduleServiceMockUp = new ScheduleServiceMockUp();
        scheduleService = new ScheduleService(restExchangeService, apiConfigurationService, serviceLocator, translatorService, enrichmentService);
    }
    
    /**
     * Test of getSchedules method, of class ScheduleService.
     *  test success with null filter map
     */
    @Test
    public void testGetSchedulesNullFilterMap() {
        System.out.println("testGetSchedulesNullFilterMap");
        scheduleServiceMockUp.initializeGetSchedulesSuccessMockUp();
        List<Schedule> result = scheduleService.getSchedules(null);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", result.get(0).getScac());
    }
    
    /**
     * Test of getSchedules method, of class ScheduleService.
     * test success with populated filter map
     */
    @Test
    public void testGetSchedulesSuccess() {
        System.out.println("testGetSchedulesSuccess");
        MultivaluedMap<String, String> filterMap = scheduleServiceMockUp.populateRequiredQueryParams();
        scheduleServiceMockUp.initializeGetSchedulesSuccessMockUp();
        List<Schedule> result = scheduleService.getSchedules(filterMap);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", result.get(0).getScac());
    }
    
    /**
     * Test of getSchedules method, of class ScheduleService.
     * test getSchedules exception handling from getApiService method
     */
    @Test
    public void testGetSchedulesGetApiServiceException() {
        System.out.println("testGetSchedulesGetApiServiceException");
        MultivaluedMap<String, String> filterMap = scheduleServiceMockUp.populateRequiredQueryParams();
        scheduleServiceMockUp.initializeGetSchedulesGetApiServicesExceptionMockUp();
        int errorCode = 999999999;
        try {
            scheduleService.getSchedules(filterMap);
        } catch(MercuryUuidException ex) {
            errorCode = ex.getErrorCode();
        }
        MercuryUuidException mex = new MercuryUuidException();
        Assert.assertEquals("Expected DEFAULT_MERCURY_EXCEPTION", mex.getErrorCode(), errorCode);
    }
    
    /**
     * Test of getSchedules method, of class ScheduleService.
     * test getSchedules exception from aggregateCarrierSchedules method
     */
    @Test
    public void testGetSchedulesAggregateCarrierSchedulesException() {
        System.out.println("testGetSchedulesAggregateCarrierSchedulesException");
        MultivaluedMap<String, String> filterMap = scheduleServiceMockUp.populateRequiredQueryParams();
        scheduleServiceMockUp.initializeGetSchedulesAggregateCarrierSchedulesExceptionMockUp();
        int errorCode = 999999999;
        try {
            scheduleService.getSchedules(filterMap);
        } catch(MercuryUuidException ex) {
            errorCode = ex.getErrorCode();
        }
        MercuryUuidException mex = new MercuryUuidException();
        Assert.assertEquals("Expected DEFAULT_MERCURY_EXCEPTION", mex.getErrorCode(), errorCode);
    }
    
    /**
     * Test of aggregateCarrierSchedules method, of class ScheduleService.
     *  test null values 
     */
    @Test
    public void testAggregateCarrierSchedulesNull() {
        System.out.println("testAggregateCarrierSchedulesNull");
        scheduleServiceMockUp.initializeAggregateCarrierSchedulesSuccessMockUp();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "aggregateCarrierSchedules",
                new Class<?>[] {List.class, Map.class},
                null, null);
        Assert.assertEquals("Expected null response ", null, result);
    }
    
    /**
     * Test of aggregateCarrierSchedules method, of class ScheduleService.
     *  test null serviceDiscoveryApis 
     */
    @Test
    public void testAggregateCarrierSchedulesNullServiceDiscoveryApis() {
        System.out.println("testAggregateCarrierSchedulesNullServiceDiscoveryApis");
        scheduleServiceMockUp.initializeAggregateCarrierSchedulesSuccessMockUp();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "aggregateCarrierSchedules",
                new Class<?>[] {List.class, Map.class},
                null, scheduleServiceMockUp.populateRequiredQueryParams());
        Assert.assertEquals("Expected null response ", null, result);
    }
    
    /**
     * Test of aggregateCarrierSchedules method, of class ScheduleService.
     *  test success
     */
    @Test
    public void testAggregateCarrierSchedulesSuccess() {
        System.out.println("testAggregateCarrierSchedulesSuccess");
        List<ServiceDiscoveryConfig> carrierResources = scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources();
        List<ServiceDiscoveryConfig> singleCarrierResource = new ArrayList<>();
        singleCarrierResource.add(carrierResources.get(0));
        scheduleServiceMockUp.initializeAggregateCarrierSchedulesSuccessMockUp();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "aggregateCarrierSchedules",
                new Class<?>[] {List.class, Map.class},
                singleCarrierResource, scheduleServiceMockUp.populateRequiredQueryParams());
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).getScac());
    }
    
    /**
     * Test of aggregateCarrierSchedules method, of class ScheduleService.
     *  test exception all doPerformRestRequest()
     */
    @Test
    public void testAggregateCarrierSchedulesDoPerformRestRequestException() {
        System.out.println("testAggregateCarrierSchedulesDoPerformRestRequestException");
        List<ServiceDiscoveryConfig> carrierResources = scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources();
        List<ServiceDiscoveryConfig> singleCarrierResource = new ArrayList<>();
        singleCarrierResource.add(carrierResources.get(0));
        scheduleServiceMockUp.initializeAggregateCarrierSchedulesDoPerformRestRequestExceptionMockUp();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "aggregateCarrierSchedules",
                new Class<?>[] {List.class, Map.class},
                singleCarrierResource, scheduleServiceMockUp.populateRequiredQueryParams());
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).getScac());
        }
    
    /**
     * Test of testMapResponse method, of class ScheduleService.
     * test mapResponse null serviceDiscoveryRTOs
     */
    @Test
    public void testMapResponseNullServiceDiscovery() {
        System.out.println("testMapResponseNullServiceDiscovery");
        scheduleServiceMockUp.initializeMapResponseTranslatorServiceSuccessMockUp();
        List<Map> restResponses = scheduleServiceMockUp.buildResponseList();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "mapResponse", ServiceDiscoveryConfig.class, restResponses);
        Assert.assertEquals("Expected null ", null, result);
    }
    
    /**
     * Test of testMapResponse method, of class ScheduleService.
     * test mapResponse null restResponses
     */
    @Test
    public void testMapResponseNullRestResponses() {
        System.out.println("testMapResponseNullRestResponses");
        scheduleServiceMockUp.initializeMapResponseTranslatorServiceSuccessMockUp();
        List<ServiceDiscoveryConfig> serviceDiscoveryRTOs = scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "mapResponse", serviceDiscoveryRTOs.get(0), List.class);
        Assert.assertEquals("Expected null ", null, result);
    }
    
    /**
     * Test of testMapResponse method, of class ScheduleService.
     * test mapResponse null serviceDiscovery && restResponses
     */
    @Test
    public void testMapResponseNullServiceDiscoveryAndRestResponses() {
        System.out.println("testMapResponseNullServiceDiscoveryAndRestResponses");
        scheduleServiceMockUp.initializeMapResponseTranslatorServiceSuccessMockUp();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "mapResponse", ServiceDiscoveryConfig.class, List.class);
        Assert.assertEquals("Expected null ", null, result);
    }
    
    /**
     * Test of testMapResponse method, of class ScheduleService.
     * test mapResponse null valued restResponses
     */
    @Test
    public void testMapResponseNullValuedRestResponses() {
        System.out.println("testMapResponseNullValuedRestResponses");
        scheduleServiceMockUp.initializeMapResponseTranslatorServiceSuccessMockUp();
        List<ServiceDiscoveryConfig> serviceDiscoveryRTOs = scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources();
        List<Map> nullValuedResponseList = scheduleServiceMockUp.buildNullValuedResponseList();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "mapResponse", serviceDiscoveryRTOs.get(0), nullValuedResponseList);
        Assert.assertEquals("Expected list size = 1 ", 1, result.size());
    }
    
    /**
     * Test of testMapResponse method, of class ScheduleService.
     * test success mapResponse
     */
    @Test
    public void testMapResponseSuccess() {
        System.out.println("testMapResponseSuccess");
        scheduleServiceMockUp.initializeMapResponseTranslatorServiceSuccessMockUp();
        List<ServiceDiscoveryConfig> serviceDiscoveryRTOs = scheduleServiceMockUp.getConfig().getServiceDiscovery().getInttraResources();
        List<Map> restResponses = scheduleServiceMockUp.buildResponseList();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "mapResponse", serviceDiscoveryRTOs.get(0), restResponses);
        Assert.assertEquals("Expected schedule does not match actual", "scac1001", result.get(0).getScac());
    }
}
