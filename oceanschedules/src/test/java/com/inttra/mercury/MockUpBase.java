package com.inttra.mercury;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.config.ApiBehavior;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.ServiceDiscovery;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchOptionalCriteria;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;

/**
 * Base class for all classes implementing mock objects
 *
 */
public class MockUpBase {

    private final ObjectMapper objectMapper = new ObjectMapper().enable(
            DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);
    private static final String INTTRA_OWNER = "inttra";
    private static final String INTTRA_ID = "0";
    private static final String SCHEDULE_TYPE = "schedule";
    private OceanSchedulesConfig config;
    private ServiceDiscoveryConfig inttraFallBackResource;
    private ServiceLocator serviceLocator;
    private List<CarrierData> carrierDataList;
    private List<Schedule> dummyScheduleList;
    private List<Map> dummyElasticScheduleList;
    private List<TransportLeg> dummyTransportLegList;
    private List dummyTransportLegListMap;
    private Map<String, Object> dummyHeaders;

    public MockUpBase() {
        ServiceDiscovery serviceDiscovery = initializeServiceDiscovery();
        ApiBehavior apiBehavior = initializeApiBehavior();
        initializeConfiguration(serviceDiscovery, apiBehavior);
        initializeServiceLocator();
        initializeCarrierDataList();
        initializeDummyScheduleList();
        initializeDummyElasticScheduleMap();
        initializeDummyTransportLegList();
        initializeDummyTransportLegListMap();
        initializeDummyHeaders();
    }

    private ApiBehavior initializeApiBehavior() {
        ApiBehavior apiBehavior = new ApiBehavior();
        apiBehavior.setMaxScheduleQueryResultSize(100);
        apiBehavior.setRestClientRetryCount(1);
        return apiBehavior;
    }

    private ServiceDiscovery initializeServiceDiscovery() {
        ServiceDiscovery serviceDiscovery = new ServiceDiscovery();
        List<ServiceDiscoveryConfig> carrierResources = new ArrayList<>();
        List<ServiceDiscoveryConfig> inttraResources = new ArrayList<>();
        ServiceDiscoveryConfig carrierResource = new ServiceDiscoveryConfig();
        carrierResource.setType("schedule");
        carrierResource.setOwner("SCAC1001");
        carrierResources.add(carrierResource);
        initializeInttraFallbackResource(inttraResources);
        serviceDiscovery.setCarrierResources(carrierResources);
        serviceDiscovery.setInttraResources(inttraResources);
        return serviceDiscovery;
    }

    private void initializeDummyElasticScheduleMap() {
        dummyElasticScheduleList = new ArrayList<>();
        Map<String, Object> map = new HashMap<>();
        map.put("_index", "dummyIndex");
        map.put("type", "dummyType");
        dummyElasticScheduleList.add(map);
    }

    private void initializeInttraFallbackResource(List<ServiceDiscoveryConfig> inttraResources) {
        ServiceDiscoveryConfig inttraScheduleResource = new ServiceDiscoveryConfig();
        inttraScheduleResource.setId(INTTRA_ID);
        inttraScheduleResource.setOwner(INTTRA_OWNER);
        inttraScheduleResource.setType(SCHEDULE_TYPE);
        inttraResources.add(inttraScheduleResource);
        inttraFallBackResource = inttraScheduleResource;
    }

    private void initializeServiceLocator() {
        serviceLocator = new ServiceLocator(config);
    }

    private void initializeConfiguration(ServiceDiscovery serviceDiscovery, ApiBehavior apiBehavior) {
        config = new OceanSchedulesConfig();
        config.setServiceDiscovery(serviceDiscovery);
        config.setApiBehavior(apiBehavior);
    }

    private void initializeCarrierDataList() {
        carrierDataList = new ArrayList<>();
        CarrierData carrierData = new CarrierData();
        carrierData.setCarrierId("myCarrierId");
        carrierData.setScacCode("scac1001");
        carrierDataList.add(carrierData);
    }

    private void initializeDummyScheduleList() {
        dummyScheduleList = new ArrayList<>();
        Schedule schedule = new Schedule();
        schedule.setScac("SCAC1001");
        dummyScheduleList.add(schedule);
    }

    private void initializeDummyTransportLegList() {
        dummyTransportLegList = new ArrayList<>();
        TransportLeg transportLeg = new TransportLeg();
        transportLeg.setTransportID("1");
        dummyTransportLegList.add(transportLeg);
    }

    private void initializeDummyTransportLegListMap() {
        dummyTransportLegListMap = new ArrayList<>();
        Map<String, String> transportLegMap = new HashMap<>();
        transportLegMap.put("transportID", "1");
        dummyTransportLegListMap.add(transportLegMap);
    }

    /**
     * these headers are used by mocks to return data or as input in unit tests that require some
     * header data. Values can be arbitrary
     */
    private void initializeDummyHeaders() {
        dummyHeaders = new HashMap<>();
        dummyHeaders.put("content-type", "application/json");
        dummyHeaders.put("accept", "application/json");
    }

    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    public String getINTTRA_OWNER() {
        return INTTRA_OWNER;
    }

    public OceanSchedulesConfig getConfig() {
        return config;
    }

    public ServiceDiscoveryConfig getInttraFallBackResource() {
        return inttraFallBackResource;
    }

    public MultivaluedMap<String, String> populateRequiredQueryParams() {
        MultivaluedMap<String, String> mvmap = new MultivaluedHashMap();
        mvmap.add(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute(), "someDate");
        mvmap.add(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute(), "ByDepartureDate");
        mvmap.add(ScheduleSearchRequiredCriteria.WEEKS_OUT.getAttribute(), "5");
        mvmap.add(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute(), "someOriginPort");
        mvmap.add(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute(), "someDestPort");
        return mvmap;
    }

    public Map<String, Object> populateDummyQueryParams() {
        Map<String, Object> map = new HashMap<>();
        map.put("aaa", "zzz");
        map.put("bbb", "yyy");
        map.put("ccc", "xxx");
        map.put(ScheduleSearchOptionalCriteria.SCACS.getAttribute(), "scac1001");
        return map;
    }

    public ServiceLocator getServiceLocator() {
        return serviceLocator;
    }

    public List<CarrierData> getCarrierDataList() {
        return carrierDataList;
    }

    public List<Schedule> getDummyScheduleList() {
        return dummyScheduleList;
    }

    public List<Map> getDummyElasticScheduleList() {
        return dummyElasticScheduleList;
    }

    public List<TransportLeg> getDummyTransportLegList() {
        return dummyTransportLegList;
    }

    public <T> List<T> getTransportLegListOfMaps() {
        return dummyTransportLegListMap;
    }

    public Map<String, Object> getDummyHeaders() {
        return dummyHeaders;
    }
}
