package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.client.external.cma.CmaClient;
import com.inttra.mercury.oceanschedules.client.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.config.ApiAggregationStrategy;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.restclient.AuthorizationService;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchOptionalCriteria;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import com.inttra.mercury.oceanschedules.util.UserSearchRequestValidator;
import com.inttra.mercury.oceanschedules.util.s3.S3Service;
import io.searchbox.client.JestClient;
import mockit.Deencapsulation;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    private final NetworkParticipantClient networkParticipantClient;

    @Mocked
    private final CarrierApiBuilderService apiConfigurationService;

    @Mocked
    private final CarrierService carrierService;

    @Mocked
    private final AuthorizationService authorizationService;

    @Mocked
    private final TranslatorService translatorService;

    @Mocked
    private final GeographyClient geoLocationService;

    @Mocked
    private CutoffOffsetService cutoffOffsetService;

    @Mocked
    private final ApiAggregationStrategy apiAggregationStrategy;

    @Mocked
    private final EnrichmentService enrichmentService;

    @Mocked
    private S3Service s3Service;

    @Mocked
    private JestClient jestClient;

    @Mocked
    private ServiceDefinition participantServiceDefinition;

    @Mocked
    private NetworkServiceClient networkServiceClient;

    @Mocked
    private ServiceDefinition geographyServiceDefinition;

    @Mocked
    UserSearchRequestValidator userSearchRequestValidator;

    @Mocked
    CmaClient cmaClient;

    @Mocked
    OceanSchedulesConfig oceanSchedulesConfig;

    public ScheduleServiceTest() throws IOException {
        scheduleServiceMockUp = new ScheduleServiceMockUp();
        serviceLocator = new ServiceLocator(scheduleServiceMockUp.getConfig());
        authorizationService = new AuthorizationService(serviceLocator);
        client = ClientBuilder.newClient();
        restExchangeService = new OceanSchedulesRestExchangeService(client, authorizationService,
                scheduleServiceMockUp.getConfig());
        networkParticipantClient = new NetworkParticipantClient(participantServiceDefinition, networkServiceClient, oceanSchedulesConfig, jestClient);
        carrierService = new CarrierService( networkParticipantClient, s3Service, scheduleServiceMockUp.getConfig(), jestClient);
        geoLocationService = new GeographyClient(geographyServiceDefinition, networkServiceClient);
        apiAggregationStrategy = new ApiAggregationStrategy(geoLocationService, cutoffOffsetService);
        translatorService = new TranslatorService(apiAggregationStrategy);
        enrichmentService = new EnrichmentService(apiAggregationStrategy);
        apiConfigurationService = new CarrierApiBuilderService(carrierService,
                serviceLocator, apiAggregationStrategy);
    }

    @Before
    public void setUp() {
        scheduleServiceMockUp = new ScheduleServiceMockUp();
        scheduleService = new ScheduleService(restExchangeService, apiConfigurationService,
                serviceLocator, translatorService, enrichmentService, geoLocationService, userSearchRequestValidator, cmaClient);

    }

    /**
     * Test of getSchedules method, of class ScheduleService. test success with null filter map
     */
    @Test
    public void testGetSchedulesNullFilterMap() {
        System.out.println("testGetSchedulesNullFilterMap");
        scheduleServiceMockUp.initializeGetSchedulesSuccessMockUp();
        List<Schedule> result = scheduleService.getSchedules(null);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", result.get(0).
                getScac());
    }

    /**
     * Test of getSchedules method, of class ScheduleService. test success with populated filter map
     */
    @Test
    public void testGetSchedulesSuccess() {
        System.out.println("testGetSchedulesSuccess");
        MultivaluedMap<String, String> filterMap = scheduleServiceMockUp.
                populateRequiredQueryParams();
        scheduleServiceMockUp.initializeGetSchedulesSuccessMockUp();
        List<Schedule> result = scheduleService.getSchedules(filterMap);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", result.get(0).
                getScac());
    }

    /**
     * Test of getSchedules method, of class ScheduleService. test getSchedules exception handling
     * from getApiService method
     */
    @Test
    public void testGetSchedulesGetApiServiceException() {
        System.out.println("testGetSchedulesGetApiServiceException");
        MultivaluedMap<String, String> filterMap = scheduleServiceMockUp.
                populateRequiredQueryParams();
        scheduleServiceMockUp.initializeGetSchedulesGetApiServicesExceptionMockUp();
        int errorCode = 999999999;
        try {
            scheduleService.getSchedules(filterMap);
        } catch (MercuryUuidException ex) {
            errorCode = ex.getErrorCode();
        }
        MercuryUuidException mex = new MercuryUuidException();
        Assert.assertEquals("Expected DEFAULT_MERCURY_EXCEPTION", mex.getErrorCode(), errorCode);
    }

    /**
     * Test of getSchedules method, of class ScheduleService. test getSchedules exception from
     * aggregateCarrierSchedules method
     */
    @Test
    public void testGetSchedulesAggregateCarrierSchedulesException() {
        System.out.println("testGetSchedulesAggregateCarrierSchedulesException");
        MultivaluedMap<String, String> filterMap = scheduleServiceMockUp.
                populateRequiredQueryParams();
        scheduleServiceMockUp.initializeGetSchedulesAggregateCarrierSchedulesExceptionMockUp();
        int errorCode = 999999999;
        try {
            scheduleService.getSchedules(filterMap);
        } catch (MercuryUuidException ex) {
            errorCode = ex.getErrorCode();
        }
        MercuryUuidException mex = new MercuryUuidException();
        Assert.assertEquals("Expected DEFAULT_MERCURY_EXCEPTION", mex.getErrorCode(), errorCode);
    }

    /**
     * Test of aggregateCarrierSchedules method, of class ScheduleService. test null values
     */
    @Test
    public void testAggregateCarrierSchedulesNull() {
        System.out.println("testAggregateCarrierSchedulesNull");
        scheduleServiceMockUp.initializeAggregateCarrierSchedulesSuccessMockUp();
        List<ServiceDiscoveryConfig> serviceDiscoveryConfigs = null;
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "aggregateCarrierSchedules",
                new Class<?>[]{List.class}, serviceDiscoveryConfigs);
        Assert.assertEquals("Expected empty list ", Collections.EMPTY_LIST, result);
    }

    /**
     * Test of aggregateCarrierSchedules method, of class ScheduleService. test null
     * serviceDiscoveryApis
     */
    @Test
    public void testAggregateCarrierSchedulesNullServiceDiscoveryApis() {
        System.out.println("testAggregateCarrierSchedulesNullServiceDiscoveryApis");
        scheduleServiceMockUp.initializeAggregateCarrierSchedulesSuccessMockUp();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "aggregateCarrierSchedules",
                new Class<?>[]{List.class}, new ArrayList<>());
        Assert.assertEquals("Expected empty list ", Collections.EMPTY_LIST, result);
    }

    /**
     * Test of aggregateCarrierSchedules method, of class ScheduleService. test success
     */
    @Test
    public void testAggregateCarrierSchedulesSuccess() {
        System.out.println("testAggregateCarrierSchedulesSuccess");
        List<ServiceDiscoveryConfig> carrierResources = scheduleServiceMockUp.getConfig().
                getServiceDiscovery().getCarrierResources();
        List<ServiceDiscoveryConfig> singleCarrierResource = new ArrayList<>();
        singleCarrierResource.add(carrierResources.get(0));
        scheduleServiceMockUp.initializeAggregateCarrierSchedulesSuccessMockUp();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "aggregateCarrierSchedules",
                new Class<?>[]{List.class}, singleCarrierResource);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "SCAC1001", result.
                get(0).getScac());
    }

    /**
     * Convenience method for getting Geography object
     * based on Requested Origin Port (from Query Parameters)
     *
     * @return
     */
    private Geography getOriginLocAsGeography(boolean valid) {
        if (valid) {
            scheduleServiceMockUp.initializeGetSearchPortAsGeographyValidMockUp();
        } else {
            scheduleServiceMockUp.initializeGetSearchPortAsGeographyInvalidMockUp();
        }
        String searchPortType = ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute();
        HashMap<String, String> queryParam = new HashMap();
        queryParam.put(searchPortType, "someOriginPort");
        return Deencapsulation.invoke(scheduleService,
                "getSearchPortAsGeography",
                new Class<?>[]{Map.class, String.class},
                queryParam,
                searchPortType
        );
    }

    /**
     * Test of getSearchPortAsGeography method, of class ScheduleService.
     * With a valid UNLOC Code
     */
    @Test
    public void testGetSearchPortAsGeographyValidUnLoc() {
        Geography result = getOriginLocAsGeography(true);
        Assert.assertEquals("Expected to find someOriginPort as Geography UNLoc ", "someOriginPort",
                result.getUnLocode());
        Assert.
                assertEquals("Expected to find 1 as Geography LocationID ", 1, result.
                        getLocationId());
    }

    /**
     * Test of getSearchPortAsGeography method, of class ScheduleService.
     * With a INVALID UNLOC Code - UNLOC is the same, location name is null
     */
    @Test
    public void testGetSearchPortAsGeographyInvalidUnLoc() {
        Geography result = getOriginLocAsGeography(false);
        Assert.assertEquals("Expected to find someOriginPort as Geography UNLoc ", "someOriginPort",
                result.getUnLocode());
        Assert.assertNull("Expected to find NULL as Geography location name ", result.
                getLocationName());
    }

    /**
     * Test of addSearchLocations method, of class ScheduleService.
     * With Valid UN LOC code and no nearby ports parameter
     */
    @Test
    public void testAddSearchLocationsValidUnlocNoNearbyParam() {
        Geography geography = getOriginLocAsGeography(true);
        String searchPortType = ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute();
        String nearbyPort = ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.
                getAttribute();
        HashMap<String, String> queryParam = new HashMap();
        queryParam.put(searchPortType, "someOriginPort");
        Deencapsulation.invoke(scheduleService,
                "addSearchLocations",
                new Class<?>[]{Map.class, Geography.class, String.class, String.class},
                queryParam,
                geography,
                searchPortType,
                nearbyPort
        );
        String[] codes = queryParam.get(searchPortType).split(",", -1);
        Assert.assertEquals("Expected to find 3 codes ", 3, codes.length);
    }

    /**
     * Test of addSearchLocations method, of class ScheduleService.
     * With Valid UN LOC code, and Nearby Ports parameter is false
     */
    @Test
    public void testAddSearchLocationsValidUnlocFalseNearbyParam() {
        Geography geography = getOriginLocAsGeography(true);
        String searchPortType = ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute();
        String nearbyPort = ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.
                getAttribute();
        HashMap<String, String> queryParam = new HashMap();
        queryParam.put(searchPortType, "someOriginPort");
        queryParam.put(nearbyPort, "false");
        Deencapsulation.invoke(scheduleService,
                "addSearchLocations",
                new Class<?>[]{Map.class, Geography.class, String.class, String.class},
                queryParam,
                geography,
                searchPortType,
                nearbyPort
        );
        String[] codes = queryParam.get(searchPortType).split(",", -1);
        Assert.assertEquals("Expected to find 3 codes ", 3, codes.length);
    }

    /**
     * Test of addSearchLocations method, of class ScheduleService.
     * With Valid UN LOC code and Nearby Ports parameter is true
     */
    @Test
    public void testAddSearchLocationsValidUnlocTrueNearbyParam() {
        Geography geography = getOriginLocAsGeography(true);
        String searchPortType = ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute();
        String nearbyPort = ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.
                getAttribute();
        HashMap<String, String> queryParam = new HashMap();
        queryParam.put(searchPortType, "someOriginPort");
        queryParam.put(nearbyPort, "true");
        Deencapsulation.invoke(scheduleService,
                "addSearchLocations",
                new Class<?>[]{Map.class, Geography.class, String.class, String.class},
                queryParam,
                geography,
                searchPortType,
                nearbyPort
        );
        String[] codes = queryParam.get(searchPortType).split(",", -1);
        Assert.assertEquals("Expected to find 5 codes ", 5, codes.length);
    }

    /**
     * Test of addSearchLocations method, of class ScheduleService.
     * With Valid UN LOC code and Nearby Ports parameter is true
     * and duplicate ports are removed
     */
    @Test
    public void testAddSearchLocationsValidUnlocTureNearbyDupPorts() {
        Geography geography = getOriginLocAsGeography(true);
        String searchPortType = ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute();
        String nearbyPort = ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.
                getAttribute();
        HashMap<String, String> queryParam = new HashMap();
        queryParam.put(searchPortType, "someOriginPort");
        queryParam.put(nearbyPort, "true");
        scheduleServiceMockUp.initializeDuplicatePortsForNearbyPortsAsSet();
        Deencapsulation.invoke(scheduleService,
                "addSearchLocations",
                new Class<?>[]{Map.class, Geography.class, String.class, String.class},
                queryParam,
                geography,
                searchPortType,
                nearbyPort
        );
        String[] codes = queryParam.get(searchPortType).split(",", -1);
        Assert.assertEquals("Expected to find 4 codes ", 4, codes.length);
    }

    /**
     * Test of addSearchLocations method, of class ScheduleService.
     * With Valid UN LOC code and Nearby Ports parameter is true
     * and no ports to add
     */
    @Test
    public void testAddSearchLocationsValidUnlocTureNearbyNoPorts() {
        Geography geography = getOriginLocAsGeography(true);
        String searchPortType = ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute();
        String nearbyPort = ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.
                getAttribute();
        HashMap<String, String> queryParam = new HashMap();
        queryParam.put(searchPortType, "someOriginPort");
        queryParam.put(nearbyPort, "true");
        scheduleServiceMockUp.initializeNoPortsForNearbyPortsAsSet();
        Deencapsulation.invoke(scheduleService,
                "addSearchLocations",
                new Class<?>[]{Map.class, Geography.class, String.class, String.class},
                queryParam,
                geography,
                searchPortType,
                nearbyPort
        );
        String[] codes = queryParam.get(searchPortType).split(",", -1);
        Assert.assertEquals("Expected to find 3 codes ", 3, codes.length);
    }

    /**
     * Test of addSearchLocations method, of class ScheduleService.
     * With Invalid UN LOC code
     */
    @Test
    public void testAddSearchLocationsInvalidUnloc() {
        Geography geography = getOriginLocAsGeography(false);
        String searchPortType = ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute();
        String nearbyPort = ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.
                getAttribute();
        HashMap<String, String> queryParam = new HashMap();
        queryParam.put(searchPortType, "someOriginPort");
        Deencapsulation.invoke(scheduleService,
                "addSearchLocations",
                new Class<?>[]{Map.class, Geography.class, String.class, String.class},
                queryParam,
                geography,
                searchPortType,
                nearbyPort
        );
        String[] codes = queryParam.get(searchPortType).split(",", -1);
        Assert.assertEquals("Expected to find 1 codes ", 1, codes.length);
    }

    /**
     * Test of aggregateCarrierSchedules method, of class ScheduleService. test exception all
     * doPerformRestRequest()
     */
    @Test
    public void testAggregateCarrierSchedulesExecuteScheduleListFutureException() {
        System.out.println("testAggregateCarrierSchedulesDoPerformRestRequestException");
        List<ServiceDiscoveryConfig> carrierResources = scheduleServiceMockUp.getConfig().
                getServiceDiscovery().getCarrierResources();
        List<ServiceDiscoveryConfig> singleCarrierResource = new ArrayList<>();
        singleCarrierResource.add(carrierResources.get(0));
        scheduleServiceMockUp.initializeAggregateCarrierSchedulesSuccessMockUp();
        List<Schedule> result = Deencapsulation.invoke(scheduleService, "aggregateCarrierSchedules",
                singleCarrierResource);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "SCAC1001", result.
                get(0).getScac());
    }

}
