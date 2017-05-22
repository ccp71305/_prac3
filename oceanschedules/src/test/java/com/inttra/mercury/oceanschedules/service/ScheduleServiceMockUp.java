package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.test.MockUpBase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
            List<ServiceDiscoveryConfig> getApiServices(final Map<String, String> queryParams, final List<ServiceDiscoveryConfig> allCarrierResources, final ServiceDiscoveryConfig inttraFallbackResource) {
                return getConfig().getServiceDiscovery().getCarrierResources();
            }
            @Mock
            List<Schedule> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final ServiceDiscoveryConfig inttraFallbackScheduleDataResource, final Map<String, String> queryParams) {
                return buildScheduleRTOs();
            }
        };
    }
    
    public void initializeGetSchedulesGetApiServicesExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            List<ServiceDiscoveryConfig> getApiServices(final Map<String, String> queryParams, final List<ServiceDiscoveryConfig> allCarrierResources, final ServiceDiscoveryConfig inttraFallbackResource) {
                throw new MercuryUuidException();
            }
            @Mock
            List<Schedule> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final ServiceDiscoveryConfig inttraFallbackScheduleDataResource, final Map<String, String> queryParams) {
                return buildScheduleRTOs();
            }
        };
    }
    
    public void initializeGetSchedulesAggregateCarrierSchedulesExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            List<ServiceDiscoveryConfig> getApiServices(final Map<String, String> queryParams, final List<ServiceDiscoveryConfig> allCarrierResources, final ServiceDiscoveryConfig inttraFallbackResource) {
                return getConfig().getServiceDiscovery().getCarrierResources();
            }
            @Mock
            List<Schedule> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final ServiceDiscoveryConfig inttraFallbackScheduleDataResource, final Map<String, String> queryParams) {
                throw new MercuryUuidException();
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
            ServiceDiscoveryConfig buildFallbackScheduleDataResource(ServiceDiscoveryConfig inttraFallbackResource, List<String> scacs, Map<String, String> queryParams) {
                inttraFallbackResource.setOwner(scacs.get(0));
                return inttraFallbackResource;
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
            ServiceDiscoveryConfig buildFallbackScheduleDataResource(ServiceDiscoveryConfig inttraFallbackResource, List<String> scacs, Map<String, String> queryParams) {
                inttraFallbackResource.setOwner(scacs.get(0));
                return inttraFallbackResource;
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
            ServiceDiscoveryConfig buildFallbackScheduleDataResource(ServiceDiscoveryConfig inttraFallbackResource, List<String> scacs, Map<String, String> queryParams) {
                inttraFallbackResource.setOwner(scacs.get(0));
                return inttraFallbackResource;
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
