package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.translator.ScheduleTranslater;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.test.MockUpBase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import mockit.Invocation;
import mockit.Mock;
import mockit.MockUp;

/**
 * Handles the creation of mock objects used with the ScheduleServiceTest class
 * 
 */
public class ScheduleServiceMockUp extends MockUpBase {
    
    public ScheduleServiceMockUp() {
    }
    
    public void initializeGetSchedulesSuccessMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            List<ServiceDiscoveryConfig> getApiServices(final Map<String, String> queryParams) {
                return getConfig().getServiceDiscovery().getCarrierResources();
            }
            @Mock
            List<Schedule> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final Map<String, String> queryParams) {
                return buildScheduleRTOs();
            }
        };
        new MockUp<ServiceLocator>() {
            @Mock
            ServiceDiscoveryConfig getInttraScheduleResource() {
                ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
                serviceDiscoveryConfig.setOwner("inttra");
                serviceDiscoveryConfig.setType("schedule");
                return serviceDiscoveryConfig;
            }
        };
        new MockUp<CarrierDataService>() {
            @Mock
            List<CarrierData> getCarrierDataByScacs(List<String> requestedScacCodes) {
                return getCarrierDataList();
            }
        };
    }
    
    public void initializeGetSchedulesGetApiServicesExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            List<ServiceDiscoveryConfig> getApiServices(final Map<String, String> queryParams) {
                throw new MercuryUuidException();
            }
            @Mock
            List<Schedule> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final Map<String, String> queryParams) {
                return buildScheduleRTOs();
            }
        };
        new MockUp<ServiceLocator>() {
            @Mock
            ServiceDiscoveryConfig getInttraScheduleResource() {
                ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
                serviceDiscoveryConfig.setOwner("inttra");
                serviceDiscoveryConfig.setType("schedule");
                return serviceDiscoveryConfig;
            }
        };
    }
    
    public void initializeGetSchedulesAggregateCarrierSchedulesExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            List<ServiceDiscoveryConfig> getApiServices(final Map<String, String> queryParams) {
                return getConfig().getServiceDiscovery().getCarrierResources();
            }
            @Mock
            List<Schedule> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final Map<String, String> queryParams) {
                throw new MercuryUuidException();
            }
        };
        new MockUp<ServiceLocator>() {
            @Mock
            ServiceDiscoveryConfig getInttraScheduleResource() {
                ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
                serviceDiscoveryConfig.setOwner("inttra");
                serviceDiscoveryConfig.setType("schedule");
                return serviceDiscoveryConfig;
            }
        };
    }
    
    public void initializeGetApiServicesSuccessMockUp() {
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            List<String> resolveRequestedScacCodes(String scacQueryParam) {
                List<String> list = new ArrayList<>();
                list.add("scac1001");
                return list;
            }
        };
        new MockUp<ScheduleService>() {
            @Mock
            ServiceDiscoveryConfig buildFallbackScheduleDataResource(List<String> scacs, Map<String, String> queryParams) {
                ServiceDiscoveryConfig inttraFallbackResource = getInttraFallBackResource();
                inttraFallbackResource.setOwner(scacs.get(0));
                return inttraFallbackResource;
            }
        };
        new MockUp<CarrierDataService>() {
            @Mock
            List<CarrierData> getCarrierDataByScacs(List<String> requestedScacCodes) {
                return getCarrierDataList();
            }
            @Mock
            void addSubscribedCarrierApis(List<CarrierData> carrierData, final Map<String, String> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
                ServiceDiscoveryConfig api = new ServiceDiscoveryConfig();
                api.setOwner("scac1001");
                apiServices.add(api);
            }
            @Mock
            void addUnsubscribedCarrierApis(List<CarrierData> carrierData, final Map<String, String> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
                apiServices.add(getInttraFallBackResource());
            }
        };
    }
    
    public void initializeGetApiServicesResolveRequestedScacCodesNullMockUp() {
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            List<String> resolveRequestedScacCodes(String scacQueryParam) {
                return null;
            }
        };
        new MockUp<ScheduleService>() {
            @Mock
            ServiceDiscoveryConfig buildFallbackScheduleDataResource(List<String> scacs, Map<String, String> queryParams) {
                ServiceDiscoveryConfig inttraFallbackResource = getInttraFallBackResource();
                inttraFallbackResource.setOwner(scacs.get(0));
                return inttraFallbackResource;
            }
        };
        new MockUp<CarrierDataService>() {
            @Mock
            List<CarrierData> getCarrierDataByScacs(List<String> requestedScacCodes) {
                return getCarrierDataList();
            }
            @Mock
            void addSubscribedCarrierApis(List<CarrierData> carrierData, final Map<String, String> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
                ServiceDiscoveryConfig api = new ServiceDiscoveryConfig();
                api.setOwner("scac1001");
                apiServices.add(api);
            }
            @Mock
            void addUnsubscribedCarrierApis(List<CarrierData> carrierData, final Map<String, String> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
                apiServices.add(getInttraFallBackResource());
            }
        };
    }
    
    public void initializeGetApiServicesResolveRequestedScacExceptionMockUp() {
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            List<String> resolveRequestedScacCodes(String scacQueryParam) {
                throw new MercuryUuidException();
            }
        };
        new MockUp<ScheduleService>() {
            @Mock
            ServiceDiscoveryConfig buildFallbackScheduleDataResource(List<String> scacs, Map<String, String> queryParams) {
                ServiceDiscoveryConfig inttraFallbackResource = getInttraFallBackResource();
                inttraFallbackResource.setOwner(scacs.get(0));
                return inttraFallbackResource;
            }
        };
        new MockUp<CarrierDataService>() {
            @Mock
            List<CarrierData> getCarrierDataByScacs(List<String> requestedScacCodes) {
                return getCarrierDataList();
            }
            @Mock
            void addSubscribedCarrierApis(List<CarrierData> carrierData, final Map<String, String> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
                ServiceDiscoveryConfig api = new ServiceDiscoveryConfig();
                api.setOwner("scac1001");
                apiServices.add(api);
            }
            @Mock
            void addUnsubscribedCarrierApis(List<CarrierData> carrierData, final Map<String, String> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
                apiServices.add(getInttraFallBackResource());
            }
        };
    }
    
    public void initializeAggregateCarrierSchedulesSuccessMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            <T> List<T> doPerformRestRequest(ServiceDiscoveryConfig serviceDiscoveryRTO, Object payload, Class<T> responseClass) {
                return (List<T>) buildResponseList();
            }
            @Mock
            List<Schedule> mapResponse(ServiceDiscoveryConfig serviceDiscoveryRTO, List<Map> scheduleResults) {
                return buildScheduleRTOs();
            }
            @Mock
            List<Map> handleFallback(ServiceDiscoveryConfig carrierApi, Map<String, String> queryParams, ExecutorService executorService) {
                List<Map> scheduleMaps = new ArrayList<>();
                Map<String, Object> schedule = new HashMap<>();
                schedule.put("scac", carrierApi.getOwner());
                scheduleMaps.add(schedule);
                return scheduleMaps;
            }
        };
    }
    
    public void initializeAggregateCarrierSchedulesDoPerformRestRequestFallbackMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            <T> List<T> doPerformRestRequest(Invocation inv, ServiceDiscoveryConfig serviceDiscoveryRTO, Object payload, Class<T> responseClass) {
                System.out.println("invocation index -> " + inv.getInvocationIndex());
                if(inv.getInvocationIndex() == 0) {
                    throw new MercuryUuidException();
                }
                else {
                    return (List<T>) buildResponseList();
                }
            }
            @Mock
            List<Schedule> mapResponse(ServiceDiscoveryConfig serviceDiscoveryRTO, List<Map> scheduleResults) {
                return buildScheduleRTOs();
            }
            @Mock
            List<Map> handleFallback(ServiceDiscoveryConfig carrierApi, Map<String, String> queryParams, ExecutorService executorService) {
                List<Map> scheduleMaps = new ArrayList<>();
                Map<String, Object> schedule = new HashMap<>();
                schedule.put("scac", carrierApi.getOwner());
                scheduleMaps.add(schedule);
                return scheduleMaps;
            }
        };
    }
    
    public void initializeAggregateCarrierSchedulesDoPerformRestRequestExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            <T> List<T> doPerformRestRequest(ServiceDiscoveryConfig serviceDiscoveryRTO, Object payload, Class<T> responseClass) {
                throw new MercuryUuidException();
            }
            @Mock
            List<Schedule> mapResponse(ServiceDiscoveryConfig serviceDiscoveryRTO, List<Map> scheduleResults) {
                return buildScheduleRTOs();
            }
            @Mock
            List<Map> handleFallback(ServiceDiscoveryConfig carrierApi, Map<String, String> queryParams, ExecutorService executorService) {
                List<Map> scheduleMaps = new ArrayList<>();
                Map<String, Object> schedule = new HashMap<>();
                schedule.put("scac", carrierApi.getOwner());
                scheduleMaps.add(schedule);
                return scheduleMaps;
            }
        };
    }
    
    public void initializeMapResponseTranslatorServiceSuccessMockUp() {
        new MockUp<TranslatorService>() {
            @Mock
            <T> List<Schedule> translate(List<T> scheduleData, ScheduleTranslater scheduleTranslator) {
                return buildScheduleRTOs();
            }
        };
    }
    
    //should coincide with buildScheduleRTOs()
    public List<Map> buildResponseList() {
        List<Map> responseList = new ArrayList<>();
        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("scac", "scac1001");
        responseList.add(responseMap);
        return responseList;
    }
    
    //should coincide with buildResponseList()
    private List<Schedule> buildScheduleRTOs() {
        List<Schedule> schedules = new ArrayList<>();
        Schedule scheduleRTO = new Schedule();
        scheduleRTO.setScac("scac1001");
        schedules.add(scheduleRTO);
        return schedules;
    }

    public List<Map> buildNullValuedResponseList() {
        List<Map> responseList = new ArrayList<>();
        responseList.add(null);
        responseList.add(null);
        responseList.add(null);
        return responseList;
    }
}
