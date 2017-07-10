package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.MockUpBase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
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
            
            List<Schedule> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final Map<String, String> queryParams) {
                return buildScheduleRTOs();
            }
        };
        new MockUp<CarrierApiConfigurationService>() {
             @Mock
             List<ServiceDiscoveryConfig> getApiServices(final Map<String, String> queryParams) {
                 return getConfig().getServiceDiscovery().getCarrierResources();
             }
        };
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            Map<String, String> resolveAllQueryParameters(MultivaluedMap<String, String> filterMap) {
                return populateDummyQueryParams();
            }
        };
        new MockUp<NetworkParticipantClient>() {
            @Mock
            List<CarrierData> getCarrierDataByScacs(List<String> requestedScacCodes) {
                return getCarrierDataList();
            }
        };
        new MockUp<EnrichmentService>() {
            @Mock
            void enrichScheduleData(List<Schedule> scheduleData) {
            }
        };
    }
    
    public void initializeGetSchedulesGetApiServicesExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            List<Schedule> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final Map<String, String> queryParams) {
                return buildScheduleRTOs();
            }
        };
        new MockUp<CarrierApiConfigurationService>() {
             @Mock
             List<ServiceDiscoveryConfig> getApiServices(final Map<String, String> queryParams) {
                 throw new MercuryUuidException();
             }
        };
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            Map<String, String> resolveAllQueryParameters(MultivaluedMap<String, String> filterMap) {
                return populateDummyQueryParams();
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
        new MockUp<EnrichmentService>() {
            @Mock
            void enrichScheduleData(List<Schedule> scheduleData) {
            }
        };
    }
    
    public void initializeGetSchedulesAggregateCarrierSchedulesExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            List<Schedule> aggregateCarrierSchedules(final List<ServiceDiscoveryConfig> serviceDiscoveryApis, final Map<String, String> queryParams) {
                throw new MercuryUuidException();
            }
        };
        new MockUp<CarrierApiConfigurationService>() {
             @Mock
             List<ServiceDiscoveryConfig> getApiServices(final Map<String, String> queryParams) {
                 return getConfig().getServiceDiscovery().getCarrierResources();
             }
        };
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            Map<String, String> resolveAllQueryParameters(MultivaluedMap<String, String> filterMap) {
                return populateDummyQueryParams();
            }
        };
        new MockUp<EnrichmentService>() {
            @Mock
            void enrichScheduleData(List<Schedule> scheduleData) {
            }
        };
    }
    
    public void initializeAggregateCarrierSchedulesSuccessMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            <T> List<T> doPerformRestRequest(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) {
                return (List<T>) buildResponseList();
            }
            @Mock
            List<Schedule> mapResponse(ServiceDiscoveryConfig serviceDiscoveryRTO, List<Map> scheduleResults) {
                return buildScheduleRTOs();
            }
            @Mock
            List<Map> handleCarrierResourceCompletionException(int index, List<ServiceDiscoveryConfig> serviceDiscoveryApis, Map<String, String> queryParams, ExecutorService executorService) {
                return buildResponseList();
            }
        };
    }
    
    public void initializeAggregateCarrierSchedulesDoPerformRestRequestFallbackMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            <T> List<T> doPerformRestRequest(Invocation inv, ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) {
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
            List<Map> handleCarrierResourceCompletionException(int index, List<ServiceDiscoveryConfig> serviceDiscoveryApis, Map<String, String> queryParams, ExecutorService executorService) {
                return buildResponseList();
            }
        };
    }
    
    public void initializeAggregateCarrierSchedulesDoPerformRestRequestExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            <T> List<T> doPerformRestRequest(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) {
                throw new MercuryUuidException();
            }
            @Mock
            List<Schedule> mapResponse(ServiceDiscoveryConfig serviceDiscoveryRTO, List<Map> scheduleResults) {
                return buildScheduleRTOs();
            }
            @Mock
            List<Map> handleCarrierResourceCompletionException(int index, List<ServiceDiscoveryConfig> serviceDiscoveryApis, Map<String, String> queryParams, ExecutorService executorService) {
                return buildResponseList();
            }
        };
    }
    
    public void initializeMapResponseTranslatorServiceSuccessMockUp() {
        new MockUp<TranslatorService>() {
            @Mock
            List<Schedule> translateCarrierSchedules(String apiOwner, List<Map> scheduleData) {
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
