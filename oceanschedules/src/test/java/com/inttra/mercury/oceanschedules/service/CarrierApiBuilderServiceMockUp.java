package com.inttra.mercury.oceanschedules.service;

import com.google.common.collect.Sets;
import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.CarrierResponse;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mockit.Mock;
import mockit.MockUp;
import org.assertj.core.util.Lists;

/**
 * handles initialization of mock ups for CarrierApiConfigurationServiceTest class
 */
public class CarrierApiBuilderServiceMockUp extends MockUpBase {

    public void initializeGetApiServicesSuccessMockUp() {
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            List<String> splitScacCodeStringToUppercase(String scacQueryParam) {
                List<String> list = new ArrayList<>();
                list.add("scac1001");
                return list;
            }
        };
        new MockUp<CarrierApiBuilderService>() {
            @Mock
            void addSubscribedCarrierApis(List<CarrierData> carrierData, Map<String, Object> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
                ServiceDiscoveryConfig api = new ServiceDiscoveryConfig();
                api.setOwner("scac1001");
                apiServices.add(api);
            }

            @Mock
            void addUnsubscribedCarrierApis(List<CarrierData> carrierData, Map<String, Object> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
                apiServices.add(getInttraFallBackResource());
            }
        };
        new MockUp<CarrierService>() {
            @Mock
            List<CarrierResponse> getCarriers() {
                CarrierResponse carrierResponse = new CarrierResponse();
                carrierResponse.setCarrierId("myCarrierId");
                carrierResponse.setScacCode("scac1001");
                return Lists.newArrayList(carrierResponse);
            }
        };
    }

    public void initializeGetApiServicesResolveRequestedScacCodesNullMockUp() {
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            List<String> splitScacCodeStringToUppercase(String scacQueryParam) {
                return null;
            }
        };
        new MockUp<CarrierApiBuilderService>() {
            @Mock
            void addSubscribedCarrierApis(List<CarrierData> carrierData, Map<String, Object> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
                ServiceDiscoveryConfig api = new ServiceDiscoveryConfig();
                api.setOwner("scac1001");
                apiServices.add(api);
            }

            @Mock
            void addUnsubscribedCarrierApis(List<CarrierData> carrierData, Map<String, Object> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
                apiServices.add(getInttraFallBackResource());
            }
        };
        new MockUp<CarrierService>() {
            @Mock
            List<CarrierResponse> getCarriers() {
                CarrierResponse carrierResponse = new CarrierResponse();
                carrierResponse.setCarrierId("myCarrierId");
                carrierResponse.setScacCode("scac1001");
                return Lists.newArrayList(carrierResponse);
            }
        };
    }

    public void initializeGetApiServicesResolveRequestedScacExceptionMockUp() {
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            List<String> splitScacCodeStringToUppercase(String scacQueryParam) {
                throw new MercuryUuidException();
            }
        };
        new MockUp<CarrierApiBuilderService>() {
            @Mock
            void addSubscribedCarrierApis(List<CarrierData> carrierData, Map<String, Object> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
                ServiceDiscoveryConfig api = new ServiceDiscoveryConfig();
                api.setOwner("scac1001");
                apiServices.add(api);
            }

            @Mock
            void addUnsubscribedCarrierApis(List<CarrierData> carrierData, Map<String, Object> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
                apiServices.add(getInttraFallBackResource());
            }
        };
        new MockUp<CarrierService>() {
            @Mock
            List<CarrierResponse> getCarriers() {
                CarrierResponse carrierResponse = new CarrierResponse();
                carrierResponse.setCarrierId("myCarrierId");
                carrierResponse.setScacCode("scac1001");
                return Lists.newArrayList(carrierResponse);
            }
        };
    }

    public void initializeGetApiServicesResolveDuplicateCarrierIdMockUp() {
        new MockUp<ServiceLocator>() {
            @Mock
            ServiceDiscoveryConfig getInttraScheduleResource() {
                return new ServiceDiscoveryConfig();
            }
        };
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            List<String> splitScacCodeStringToUppercase(String scacQueryParam) {
                return Lists.newArrayList("scac");
            }
        };
        new MockUp<CarrierApiBuilderService>() {
            @Mock
            void addSubscribedCarrierApis(List<CarrierData> carrierData, Map<String, Object> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
            }

            @Mock
            Set<ServiceDiscoveryConfig> configureStaticElasticSearchRequestProperties(Map<String, Object> queryParams,
                    ServiceDiscoveryConfig serviceDiscoveryConfig) {
                return Sets.newHashSet(serviceDiscoveryConfig);
            }
        };
        new MockUp<CarrierService>() {
            @Mock
            List<CarrierResponse> getCarriers() {
                CarrierResponse carrierResponse = new CarrierResponse();
                carrierResponse.setScacCode("scac");
                return Lists.newArrayList(carrierResponse);
            }
        };
    }
}
