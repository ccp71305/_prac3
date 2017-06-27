package com.inttra.mercury.oceanschedules.client;

import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mockit.Mock;
import mockit.MockUp;


/**
 * handles initialization of mock ups for CarrierDataServiceTest
 *
 */
public class NetworkParticipantClientMockUp extends MockUpBase {

    public void initializeGetCarrierDataByScacsSuccessMockUp() {
        new MockUp<ServiceLocator>() {
            @Mock
            ServiceDiscoveryConfig getCarrierDataResource() {
                return buildCarrierDataResource();
            }
        };
        new MockUp<NetworkParticipantClient>() {
            @Mock
            <T> List<T> doPerformRestRequest(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) {
                return (List<T>) buildCarrierDataResponseList();
            }
            @Mock
            List<CarrierData> buildCarrierData(List<Map> carrierDataMap) {
                return getCarrierDataList();
            }
        };
    }
    
    public void initializeGetCarrierDataByScacsCarrierDataResourceNullMockUp() {
        new MockUp<ServiceLocator>() {
            @Mock
            ServiceDiscoveryConfig getCarrierDataResource() {
                return null;
            }
        };
        new MockUp<NetworkParticipantClient>() {
            @Mock
            <T> List<T> doPerformRestRequest(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) {
                return (List<T>) buildCarrierDataResponseList();
            }
            @Mock
            List<CarrierData> buildCarrierData(List<Map> carrierDataMap) {
                return getCarrierDataList();
            }
        };
    }
    
    public void initializeGetCarrierDataByScacsRestResponseNullMockUp() {
        new MockUp<ServiceLocator>() {
            @Mock
            ServiceDiscoveryConfig getCarrierDataResource() {
                return buildCarrierDataResource();
            }
        };
        new MockUp<NetworkParticipantClient>() {
            @Mock
            <T> List<T> doPerformRestRequest(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) {
                return null;
            }
            @Mock
            List<CarrierData> buildCarrierData(List<Map> carrierDataMap) {
                return getCarrierDataList();
            }
        };
    }
    
    public void initializeGetCarrierDataByScacsCarrierDataNullMockUp() {
        new MockUp<ServiceLocator>() {
            @Mock
            ServiceDiscoveryConfig getCarrierDataResource() {
                return buildCarrierDataResource();
            }
        };
        new MockUp<NetworkParticipantClient>() {
            @Mock
            <T> List<T> doPerformRestRequest(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) {
                return (List<T>) buildCarrierDataResponseList();
            }
            @Mock
            List<CarrierData> buildCarrierData(List<Map> carrierDataMap) {
                return null;
            }
        };
    }
    
    public void initializeBuildCarrierDataSuccessMockUp() {
        new MockUp<NetworkParticipantClient>() {
            @Mock
            CarrierData mapCarrierData(Map carrierMap) {
                return getCarrierDataList().get(0);
            }
        };
    }
    
    public void initializeBuildCarrierDataMapNullCarrierDataMockUp() {
        new MockUp<NetworkParticipantClient>() {
            @Mock
            CarrierData mapCarrierData(Map carrierMap) {
                return null;
            }
        };
    }
    
    public void initializeBuildCarrierDataMapCarrierDataExceptionMockUp() {
        new MockUp<NetworkParticipantClient>() {
            @Mock
            CarrierData mapCarrierData(Map carrierMap) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION);
            }
        };
    }
    
    private List<Map<String, Object>> buildCarrierDataResponseList() {
        List<Map<String, Object>> carrierResponse = new ArrayList<>();
        Map<String, Object> carrierData = new HashMap<>();
        carrierData.put("id", 53);
        carrierData.put("globalId", 3);
        carrierData.put("name", "HAMBURG SUD");
        carrierResponse.add(carrierData);
        return carrierResponse;
    }
    
    private ServiceDiscoveryConfig buildCarrierDataResource() {
        ServiceDiscoveryConfig carrierResource = new ServiceDiscoveryConfig();
        carrierResource.setOwner("inttra");
        carrierResource.setType("carrierData");
        return carrierResource;
    }
}
