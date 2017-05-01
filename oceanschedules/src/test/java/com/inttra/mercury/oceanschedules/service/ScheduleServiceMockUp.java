package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.model.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.ScheduleRTO;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.test.MockUpBase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.core.MultivaluedMap;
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
            List<ServiceDiscoveryConfig> getApiServices(final MultivaluedMap<String, String> filterMap, final List<ServiceDiscoveryConfig> allCarrierResources, final ServiceDiscoveryConfig inttraFallbackResource) {
                return getConfig().getServiceDiscovery().getCarrierResources();
            }
            @Mock
            List<ScheduleRTO> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final ServiceDiscoveryConfig inttraFallbackScheduleDataResource) {
                return buildScheduleRTOs();
            }
        };
    }
    
    public void initializeGetSchedulesGetApiServicesExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            List<ServiceDiscoveryConfig> getApiServices(final MultivaluedMap<String, String> filterMap, final List<ServiceDiscoveryConfig> allCarrierResources, final ServiceDiscoveryConfig inttraFallbackResource) {
                throw new MercuryUuidException();
            }
            @Mock
            List<ScheduleRTO> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final ServiceDiscoveryConfig inttraFallbackScheduleDataResource) {
                return buildScheduleRTOs();
            }
        };
    }
    
    public void initializeGetSchedulesAggregateCarrierSchedulesExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            List<ServiceDiscoveryConfig> getApiServices(final MultivaluedMap<String, String> filterMap, final List<ServiceDiscoveryConfig> allCarrierResources, final ServiceDiscoveryConfig inttraFallbackResource) {
                return getConfig().getServiceDiscovery().getCarrierResources();
            }
            @Mock
            List<ScheduleRTO> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final ServiceDiscoveryConfig inttraFallbackScheduleDataResource) {
                throw new MercuryUuidException();
            }
        };
    }
    
    public void initializeGetApiServicesSuccessMockUp() {
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            List<String> resolveRequestedScacCodes(MultivaluedMap<String, String> filterMap) {
                List<String> list = new ArrayList<>();
                list.add("scac1001");
                return list;
            }
        };
    }
    
    public void initializeGetApiServicesResolveRequestedScacCodesNullMockUp() {
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            List<String> resolveRequestedScacCodes(MultivaluedMap<String, String> filterMap) {
                return null;
            }
        };
    }
    
    public void initializeGetApiServicesResolveRequestedScacExceptionMockUp() {
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            List<String> resolveRequestedScacCodes(MultivaluedMap<String, String> filterMap) {
                throw new MercuryUuidException();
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
            List<ScheduleRTO> mapResponse(ServiceDiscoveryConfig serviceDiscoveryRTO, List<Map> scheduleResults) {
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
            List<ScheduleRTO> mapResponse(ServiceDiscoveryConfig serviceDiscoveryRTO, List<Map> scheduleResults) {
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
            List<ScheduleRTO> mapResponse(ServiceDiscoveryConfig serviceDiscoveryRTO, List<Map> scheduleResults) {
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
    private List<ScheduleRTO> buildScheduleRTOs() {
        List<ScheduleRTO> schedules = new ArrayList<>();
        ScheduleRTO scheduleRTO = new ScheduleRTO();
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
