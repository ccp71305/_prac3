package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.GeographyIdentifier;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.LocationIdentifierAssociation;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.LocationIdentifierType;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import mockit.Invocation;
import mockit.Mock;
import mockit.MockUp;

import javax.ws.rs.core.MultivaluedMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.Function;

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
            List<Schedule> aggregateCarrierSchedules(
                    final List<ServiceDiscoveryConfig> serviceDiscoveryApis) {
                return buildScheduleRTOs();
            }
        };
        new MockUp<CarrierApiBuilderService>() {
            @Mock
            List<ServiceDiscoveryConfig> getApiServices(final Map<String, Object> queryParams) {
                return getConfig().getServiceDiscovery().getCarrierResources();
            }
        };
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            Map<String, Object> resolveAllQueryParameters(MultivaluedMap<String, String> filterMap) {
                return populateDummyQueryParams();
            }
        };
        new MockUp<CarrierService>() {
            @Mock
            List<CarrierData> getCarriers() {
                return getCarrierDataList();
            }
        };
        new MockUp<ScheduleService>() {
            @Mock
            Geography getSearchPortAsGeography(Map<String, Object> queryParams,
                                               String searchPortType) {
                return new Geography();
            }
        };
        new MockUp<ScheduleService>() {
            @Mock
            void addSearchLocations(Map<String, Object> queryParams,
                                    Geography geography,
                                    String searchPortType) {
            }
        };

    }

    public void initializeGetSchedulesGetApiServicesExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            List<Schedule> aggregateCarrierSchedules(
                    final List<ServiceDiscoveryConfig> serviceDiscoveryApis,
                    final Map<String, Object> queryParams) {
                return buildScheduleRTOs();
            }
        };
        new MockUp<CarrierApiBuilderService>() {
            @Mock
            List<ServiceDiscoveryConfig> getApiServices(final Map<String, Object> queryParams) {
                throw new MercuryUuidException();
            }
        };
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            Map<String, Object> resolveAllQueryParameters(MultivaluedMap<String, String> filterMap) {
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
        new MockUp<ScheduleService>() {
            @Mock
            Geography getSearchPortAsGeography(Map<String, Object> queryParams,
                                               String searchPortType) {
                return new Geography();
            }
        };
        new MockUp<ScheduleService>() {
            @Mock
            void addSearchLocations(Map<String, Object> queryParams,
                                    Geography geography,
                                    String searchPortType) {
                return;
            }
        };
    }

    public void initializeGetSchedulesAggregateCarrierSchedulesExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            List<Schedule> aggregateCarrierSchedules(
                    final List<ServiceDiscoveryConfig> serviceDiscoveryApis) {
                throw new MercuryUuidException();
            }
        };
        new MockUp<CarrierApiBuilderService>() {
            @Mock
            List<ServiceDiscoveryConfig> getApiServices(final Map<String, Object> queryParams) {
                return getConfig().getServiceDiscovery().getCarrierResources();
            }
        };
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            Map<String, Object> resolveAllQueryParameters(MultivaluedMap<String, String> filterMap) {
                return populateDummyQueryParams();
            }
        };
        new MockUp<ScheduleService>() {
            @Mock
            Geography getSearchPortAsGeography(Map<String, Object> queryParams,
                                               String searchPortType) {
                return new Geography();
            }
        };
        new MockUp<ScheduleService>() {
            @Mock
            void addSearchLocations(Map<String, Object> queryParams,
                                    Geography geography,
                                    String searchPortType) {
                return;
            }
        };
    }

    public void initializeAggregateCarrierSchedulesSuccessMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            Function<Integer, CompletableFuture<List<Schedule>>> executeScheduleListFuture(
                    List<ServiceDiscoveryConfig> serviceDiscoveryApis) {
                return (Integer integer) -> CompletableFuture.supplyAsync(() ->
                        getDummyScheduleList());
            }
        };
    }

    public void initializeGetSearchPortAsGeographyValidMockUp() {
        new MockUp<ServiceLocator>() {
            @Mock
            HashSet<String> getNearbyPortsAsSet(String unLocationCodePort) {
                HashSet<String> nearbyPorts = new HashSet<>();
                nearbyPorts.add("Port 1");
                nearbyPorts.add("Port 2");
                return nearbyPorts;
            }
        };
        new MockUp<GeographyClient>() {
            @Mock
            Optional<Geography> getGeoLocationDataByCode(String geoLocationPort) {
                Geography g = new Geography();
                g.setUnLocode(geoLocationPort);
                g.setLocationId(1);
                LocationIdentifierAssociation locationIdentifierAssociation =
                        new LocationIdentifierAssociation();
                locationIdentifierAssociation.setValue("AssociatedID-1");
                g.setIdentifierAssociations(Arrays.asList(locationIdentifierAssociation));
                GeographyIdentifier<LocationIdentifierType> identifier = new GeographyIdentifier<>();
                identifier.setValue("OldCode");
                g.setIdentifiers(Arrays.asList(identifier));
                return Optional.of(g);
            }
        };
    }

    public void initializeDuplicatePortsForNearbyPortsAsSet() {
        new MockUp<ServiceLocator>() {
            @Mock
            HashSet<String> getNearbyPortsAsSet(String unLocationCodePort) {
                HashSet<String> nearbyPorts = new HashSet<>();
                nearbyPorts.add("Port 1");
                nearbyPorts.add("someOriginPort");
                return nearbyPorts;
            }
        };
    }

    public void initializeNoPortsForNearbyPortsAsSet() {
        new MockUp<ServiceLocator>() {
            @Mock
            HashSet<String> getNearbyPortsAsSet(String unLocationCodePort) {
                return new HashSet<>();
            }
        };
    }

    public void initializeGetSearchPortAsGeographyInvalidMockUp() {
        new MockUp<ServiceLocator>() {
            @Mock
            HashSet<String> getNearbyPortsAsSet(String unLocationCodePort) {
                return new HashSet<>();
            }
        };
        new MockUp<GeographyClient>() {
            @Mock
            Optional<Geography> getGeoLocationDataByCode(String geoLocationPort) {
                return Optional.empty();
            }
        };
    }

    public void initializeExecuteScheduleListFutureSuccessMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            <T> List<T> exchange(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) {
                return (List<T>) buildResponseList();
            }

            @Mock
            List<Map> handleCarrierResourceCompletionException(int index,
                                                               List<ServiceDiscoveryConfig> serviceDiscoveryApis,
                                                               Map<String, Object> queryParams, ExecutorService executorService) {
                return buildResponseList();
            }
        };

        new MockUp<EnrichmentService>() {
            @Mock
            void enrichScheduleData(List<Schedule> scheduleData) {
            }
        };
    }

    public void initializeExecuteScheduleListFutureExchangeFallbackMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            <T> List<T> exchange(Invocation inv, ServiceDiscoveryConfig serviceDiscoveryRTO,
                                 Class<T> responseClass) {
                System.out.println("invocation index -> " + inv.getInvocationIndex());
                if (inv.getInvocationIndex() == 0) {
                    throw new MercuryUuidException();
                } else {
                    return (List<T>) buildResponseList();
                }
            }

            @Mock
            List<Map> handleCarrierResourceCompletionException(int index,
                                                               List<ServiceDiscoveryConfig> serviceDiscoveryApis,
                                                               Map<String, Object> queryParams, ExecutorService executorService) {
                return buildResponseList();
            }
        };

        new MockUp<EnrichmentService>() {
            @Mock
            void enrichScheduleData(List<Schedule> scheduleData) {
            }
        };
    }

    public void initializeExecuteScheduleListFutureExchangeExceptionMockUp() {
        new MockUp<ScheduleService>() {
            @Mock
            <T> List<T> exchange(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) {
                throw new MercuryUuidException();
            }

            @Mock
            List<Map> handleCarrierResourceCompletionException(int index,
                                                               List<ServiceDiscoveryConfig> serviceDiscoveryApis,
                                                               Map<String, Object> queryParams, ExecutorService executorService) {
                return buildResponseList();
            }
        };

        new MockUp<EnrichmentService>() {
            @Mock
            void enrichScheduleData(List<Schedule> scheduleData) {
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
