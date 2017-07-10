package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import mockit.Mock;
import mockit.MockUp;


/**
 * handles initialization of mock ups for CarrierApiConfigurationServiceTest class
 *
 */
public class CarrierApiConfigurationServiceMockUp extends MockUpBase {

    public void initializeGetApiServicesSuccessMockUp() {
        new MockUp<ScheduleSearchHelper>() {
            @Mock
            List<String> resolveRequestedScacCodes(String scacQueryParam) {
                List<String> list = new ArrayList<>();
                list.add("scac1001");
                return list;
            }
        };
        new MockUp<CarrierApiConfigurationService>() {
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
        new MockUp<NetworkParticipantClient>() {
            @Mock
            List<CarrierData> getCarrierDataByScacs(List<String> requestedScacCodes) {
                return getCarrierDataList();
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
        new MockUp<CarrierApiConfigurationService>() {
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
        new MockUp<NetworkParticipantClient>() {
            @Mock
            List<CarrierData> getCarrierDataByScacs(List<String> requestedScacCodes) {
                return getCarrierDataList();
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
        new MockUp<CarrierApiConfigurationService>() {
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
        new MockUp<NetworkParticipantClient>() {
            @Mock
            List<CarrierData> getCarrierDataByScacs(List<String> requestedScacCodes) {
                return getCarrierDataList();
            }
        };
    }
}
