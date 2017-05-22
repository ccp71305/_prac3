package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchCriteria;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.client.Client;
import javax.ws.rs.core.MultivaluedMap;
import mockit.Deencapsulation;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Unit tests for the ScheduleService class
 * 
 */
@RunWith(JMockit.class)
public class ScheduleServiceTest {
    
    private final ScheduleService scheduleService;
    private final ScheduleServiceMockUp scheduleServiceMockUp;
    
    @Mocked
    private Client client;
    
    public ScheduleServiceTest() {
        scheduleServiceMockUp = new ScheduleServiceMockUp();
        scheduleService = new ScheduleService(client, scheduleServiceMockUp.getConfig());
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
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null all
     */
    @Test
    public void testGetApiServicesNullAll() {
        System.out.println("testGetApiServicesNullAll");
        scheduleServiceMockUp.initializeGetApiServicesSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    null, null, null);
        } catch(MercuryOSServiceException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED", MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null filterMap
     */
    @Test
    public void testGetApiServicesNullFilterMap() {
        System.out.println("testGetApiServicesNullFilterMap");
        scheduleServiceMockUp.initializeGetApiServicesSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    null, scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources(), scheduleServiceMockUp.getInttraFallBackResource());
        } catch(MercuryOSRequestException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null carrierResources
     */
    @Test
    public void testGetApiServicesNullCarrierResource() {
        System.out.println("testGetApiServicesNullCarrierResource");
        scheduleServiceMockUp.initializeGetApiServicesSuccessMockUp();
        Map<String, String> validScacQueryParams = new HashMap<>();
        validScacQueryParams.put(ScheduleSearchCriteria.SCAC.getAttribute(), "scac1001");
        List<ServiceDiscoveryConfig> result = Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    validScacQueryParams, null, scheduleServiceMockUp.getInttraFallBackResource());
        Assert.assertEquals("Expected single result ", 1, result.size());
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null inttraFallbackResource
     */
    @Test
    public void testGetApiServicesNullInttraFallbackResource() {
        System.out.println("testGetApiServicesNullInttraFallbackResource");
        scheduleServiceMockUp.initializeGetApiServicesSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    scheduleServiceMockUp.populateDummyQueryParams(), scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources(), null);
        } catch(MercuryOSServiceException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED", MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null filterMap plus inttraFallbackResource
     */
    @Test
    public void testGetApiServicesNullFilterMapPlusNullInttraFallback() {
        System.out.println("testGetApiServicesNullFilterMapPlusNullInttraFallback");
        scheduleServiceMockUp.initializeGetApiServicesSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    null, scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources(), null);
        } catch(MercuryOSServiceException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED", MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null filterMap plus carrierResources
     */
    @Test
    public void testGetApiServicesNullFilterMapPlusNullCarrierResources() {
        System.out.println("testGetApiServicesNullFilterMapPlusNullCarrierResources");
        scheduleServiceMockUp.initializeGetApiServicesSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    null, null, scheduleServiceMockUp.getInttraFallBackResource());
        } catch(MercuryOSRequestException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null carrierResources plus null inttraFallbackResource
     */
    @Test
    public void testGetApiServicesNullCarrierResourcesPlusNullInttraFallback() {
        System.out.println("testGetApiServicesNullCarrierResourcesPlusNullInttraFallback");
        scheduleServiceMockUp.initializeGetApiServicesSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    null, null, scheduleServiceMockUp.getInttraFallBackResource());
        } catch(MercuryOSRequestException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices success
     */
    @Test
    public void testGetApiServicesSuccess() {
        System.out.println("testGetApiServicesSuccess");
        scheduleServiceMockUp.initializeGetApiServicesSuccessMockUp();
        List<ServiceDiscoveryConfig> result = Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    scheduleServiceMockUp.populateDummyQueryParams(), scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources(), scheduleServiceMockUp.getInttraFallBackResource());
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", result.get(0).getOwner());
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null all requestedScacCodes null
     */
    @Test
    public void testGetApiServicesNullAllRequestedScacNull() {
        System.out.println("testGetApiServicesNullAllRequestedScacNull");
        scheduleServiceMockUp.initializeGetApiServicesResolveRequestedScacCodesNullMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    null, null, null);
        } catch(MercuryOSServiceException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED", MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null filterMap requestedScacCodes null
     */
    @Test
    public void testGetApiServicesNullFilterMapRequestedScacNull() {
        System.out.println("testGetApiServicesNullFilterMapRequestedScacNull");
        scheduleServiceMockUp.initializeGetApiServicesResolveRequestedScacCodesNullMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    null, scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources(), scheduleServiceMockUp.getInttraFallBackResource());
        } catch(MercuryOSRequestException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null carrierResources requestedScacCodes null
     */
    @Test
    public void testGetApiServicesNullCarrierResourceRequestedScacNull() {
        System.out.println("testGetApiServicesNullCarrierResourceRequestedScacNull");
        scheduleServiceMockUp.initializeGetApiServicesResolveRequestedScacCodesNullMockUp();
        List<ServiceDiscoveryConfig> result = Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    scheduleServiceMockUp.populateDummyQueryParams(), null, scheduleServiceMockUp.getInttraFallBackResource());
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null inttraFallbackResource and requestedScacCodes null
     */
    @Test
    public void testGetApiServicesNullInttraFallbackResourceRequestedScacNull() {
        System.out.println("testGetApiServicesNullInttraFallbackResourceRequestedScacNull");
        scheduleServiceMockUp.initializeGetApiServicesResolveRequestedScacCodesNullMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    scheduleServiceMockUp.populateDummyQueryParams(), scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources(), null);
        } catch(MercuryOSServiceException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED", MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null filterMap plus inttraFallbackResource and requestedScacCodes null
     */
    @Test
    public void testGetApiServicesNullFilterMapPlusNullInttraFallbackRequestedScacNull() {
        System.out.println("testGetApiServicesNullFilterMapPlusNullInttraFallbackRequestedScacNull");
        scheduleServiceMockUp.initializeGetApiServicesResolveRequestedScacCodesNullMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    null, scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources(), null);
        } catch(MercuryOSServiceException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED", MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null filterMap plus carrierResources requestedScacCodes null
     */
    @Test
    public void testGetApiServicesNullFilterMapPlusNullCarrierResourcesRequestedScacNull() {
        System.out.println("testGetApiServicesNullFilterMapPlusNullCarrierResourcesRequestedScacNull");
        scheduleServiceMockUp.initializeGetApiServicesResolveRequestedScacCodesNullMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    null, null, scheduleServiceMockUp.getInttraFallBackResource());
        } catch(MercuryOSRequestException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null carrierResources plus null inttraFallbackResource and requestedScacCodes null
     */
    @Test
    public void testGetApiServicesNullCarrierResourcesPlusNullInttraFallbackRequestedScacNull() {
        System.out.println("testGetApiServicesNullCarrierResourcesPlusNullInttraFallbackRequestedScacNull");
        scheduleServiceMockUp.initializeGetApiServicesResolveRequestedScacCodesNullMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    null, null, scheduleServiceMockUp.getInttraFallBackResource());
        } catch(MercuryOSRequestException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices success and requestedScacCodes null
     */
    @Test
    public void testGetApiServicesSuccessRequestedScacNull() {
        System.out.println("testGetApiServicesSuccessRequestedScacNull");
        scheduleServiceMockUp.initializeGetApiServicesResolveRequestedScacCodesNullMockUp();
        List<ServiceDiscoveryConfig> result = Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    scheduleServiceMockUp.populateDummyQueryParams(), scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources(), scheduleServiceMockUp.getInttraFallBackResource());
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices success and requestedScacCodes exception
     */
    @Test
    public void testGetApiServicesSuccessRequestedScacException() {
        System.out.println("testGetApiServicesSuccessRequestedScacException");
        scheduleServiceMockUp.initializeGetApiServicesResolveRequestedScacExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                scheduleServiceMockUp.populateDummyQueryParams(), scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources(), scheduleServiceMockUp.getInttraFallBackResource());
        } catch(MercuryUuidException mux) {
            errorCode = mux.getErrorCode();
        }
        MercuryUuidException mex = new MercuryUuidException();
        Assert.assertEquals("Expected exception type default uuid exception", mex.getErrorCode(), errorCode);
    }
    
    /**
     * Test of test getApiServices method, of class ScheduleService.
     * test getApiServices null all and requestedScacCodes exception
     */
    @Test
    public void testGetApiServicesNullAllRequestedScacException() {
        System.out.println("testGetApiServicesSuccessRequestedScacException");
        scheduleServiceMockUp.initializeGetApiServicesResolveRequestedScacExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(scheduleService, "getApiServices",
                    new Class<?>[] {Map.class, List.class, ServiceDiscoveryConfig.class},
                    null, null, null);
        } catch(MercuryOSServiceException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED", MercuryOSServiceException.MER_OSSVC_EX.INTTRA_FALLBACK_SCHEDULE_DATA_RESOURCE_NOT_DEFINED.getErrorCode(), errorCode);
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
                new Class<?>[] {List.class, ServiceDiscoveryConfig.class, Map.class},
                null, null, null);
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
                new Class<?>[] {List.class, ServiceDiscoveryConfig.class, Map.class},
                null, scheduleServiceMockUp.getInttraFallBackResource(), scheduleServiceMockUp.populateRequiredQueryParams());
        Assert.assertEquals("Expected null response ", null, result);
    }
    
    /**
     * Test of aggregateCarrierSchedules method, of class ScheduleService.
     *  test null inttraFallbackResource 
     */
    @Test
    public void testAggregateCarrierSchedulesNullInttraFallbackResource() {
        System.out.println("testAggregateCarrierSchedulesNullInttraFallbackResource");
        List<ServiceDiscoveryConfig> carrierResources = scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources();
        List<ServiceDiscoveryConfig> singleCarrierResource = new ArrayList<>();
        singleCarrierResource.add(carrierResources.get(0));
        scheduleServiceMockUp.initializeAggregateCarrierSchedulesDoPerformRestRequestFallbackMockUp();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "aggregateCarrierSchedules",
                new Class<?>[] {List.class, ServiceDiscoveryConfig.class, Map.class},
                singleCarrierResource, null, scheduleServiceMockUp.populateRequiredQueryParams());
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).getScac());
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
                new Class<?>[] {List.class, ServiceDiscoveryConfig.class, Map.class},
                singleCarrierResource, scheduleServiceMockUp.getInttraFallBackResource(), scheduleServiceMockUp.populateRequiredQueryParams());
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
                new Class<?>[] {List.class, ServiceDiscoveryConfig.class, Map.class},
                singleCarrierResource, scheduleServiceMockUp.getInttraFallBackResource(), scheduleServiceMockUp.populateRequiredQueryParams());
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).getScac());
    }
    
    /**
     * Test of testMapResponse method, of class ScheduleService.
     * test mapResponse null serviceDiscoveryRTOs
     */
    @Test
    public void testMapResponseNullServiceDiscovery() {
        System.out.println("testMapResponseNullServiceDiscovery");
        List<Map> restResponses = scheduleServiceMockUp.buildResponseList();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "mapResponse", ServiceDiscoveryConfig.class, restResponses);
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }
    
    /**
     * Test of testMapResponse method, of class ScheduleService.
     * test mapResponse null restResponses
     */
    @Test
    public void testMapResponseNullRestResponses() {
        System.out.println("testMapResponseNullRestResponses");
        List<ServiceDiscoveryConfig> serviceDiscoveryRTOs = scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "mapResponse", serviceDiscoveryRTOs.get(0), List.class);
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }
    
    /**
     * Test of testMapResponse method, of class ScheduleService.
     * test mapResponse null serviceDiscovery && restResponses
     */
    @Test
    public void testMapResponseNullServiceDiscoveryAndRestResponses() {
        System.out.println("testMapResponseNullServiceDiscoveryAndRestResponses");
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "mapResponse", ServiceDiscoveryConfig.class, List.class);
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }
    
    /**
     * Test of testMapResponse method, of class ScheduleService.
     * test mapResponse null valued restResponses
     */
    @Test
    public void testMapResponseNullValuedRestResponses() {
        System.out.println("testMapResponseNullServiceDiscoveryAndRestResponses");
        List<ServiceDiscoveryConfig> serviceDiscoveryRTOs = scheduleServiceMockUp.getConfig().getServiceDiscovery().getCarrierResources();
        List<Map> nullValuedResponseList = scheduleServiceMockUp.buildNullValuedResponseList();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "mapResponse", serviceDiscoveryRTOs.get(0), nullValuedResponseList);
        Assert.assertEquals("Expected empty list ", 0, result.size());
    }
    
    /**
     * Test of testMapResponse method, of class ScheduleService.
     * test success mapResponse
     */
    @Test
    public void testMapResponseSuccess() {
        System.out.println("testMapResponseSuccess");
        List<ServiceDiscoveryConfig> serviceDiscoveryRTOs = scheduleServiceMockUp.getConfig().getServiceDiscovery().getInttraResources();
        List<Map> restResponses = scheduleServiceMockUp.buildResponseList();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "mapResponse", serviceDiscoveryRTOs.get(0), restResponses);
        Assert.assertEquals("Expected schedule does not match actual", restResponses.get(0).get("scac"), result.get(0).getScac());
    }
}
