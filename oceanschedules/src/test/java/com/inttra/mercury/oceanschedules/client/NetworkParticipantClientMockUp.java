package com.inttra.mercury.oceanschedules.client;

import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;

import java.io.IOException;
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
            public List<CarrierData> getAllCarrierData() {
                return new ArrayList<CarrierData>();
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

    public void initializeGetAllCarrierDataMockUp() {
        new MockUp<ServiceLocator>() {
            @Mock
            ServiceDiscoveryConfig getCarrierDataResource() {
                return buildCarrierDataResource();
            }
        };
        new MockUp<OceanSchedulesRestExchangeService>() {
            @Mock
            public <T> List<T> exchange(ServiceDiscoveryConfig serviceDiscoveryRTO, Class<T> responseClass) {
                if ( ((String)serviceDiscoveryRTO.getQueryParams().get(NetworkParticipantClient.NETWORK_FUNCTION_CODE)).equalsIgnoreCase(CarrierNetworkFunctionCode.CARRIER_VO.getAttribute())) {
                    return (List<T>) buildCarrierDataResponseList();
                } else if ( ((String)serviceDiscoveryRTO.getQueryParams().get(NetworkParticipantClient.NETWORK_FUNCTION_CODE)).equalsIgnoreCase(CarrierNetworkFunctionCode.CARRIER_NVO.getAttribute())) {
                    return (List<T>) buildNVOCarrierResponseList();
                } else {
                    return new ArrayList<T>();
                }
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

    private List<Map<String, Object>> buildNVOCarrierResponseList() {
        List<Map<String, Object>> carrierResponse = new ArrayList<>();
        String responseJsonString = "{" +
                "\"id\": 176," +
                "\"name\": \"THE CONTAINERSHIP COMPANY\"," +
                "\"name1\": \"THE CONTAINERSHIP COMPANY\"," +
                "\"registered\": true," +
                "\"headquarter\": false," +
                "\"address\": []," +
                "\"identifier\": [" +
                "{" +
                "\"type\": \"carrierId\"," +
                "\"value\": \"160\"," +
                "\"effectiveFromUtc\": \"2017-01-01 12:00:00\"," +
                "\"lastModifiedDateUtc\": \"2017-08-18 12:00:00\"," +
                "\"lastModifiedBy\": \"Admin\"" +
                "}," +
                "{" +
                "\"type\": \"inttraCompanyId\"," +
                "\"value\": \"871567\"," +
                "\"effectiveFromUtc\": \"2017-01-01 12:00:00\"," +
                "\"lastModifiedDateUtc\": \"2017-08-18 12:00:00\"," +
                "\"lastModifiedBy\": \"Admin\"" +
                "}," +
                "{" +
                "\"type\": \"scacCode\"," +
                "\"value\": \"TCGU\"," +
                "\"effectiveFromUtc\": \"2017-01-01 12:00:00\"," +
                "\"lastModifiedDateUtc\": \"2017-08-18 12:00:00\"," +
                "\"lastModifiedBy\": \"Admin\"" +
                "}" +
                "]," +
                "\"networkFunction\": [" +
                "{" +
                "\"functionCode\": \"Carrier_NVO\"," +
                "\"lastModifiedDateUtc\": \"2017-08-18 12:00:00\"," +
                "\"lastModifiedBy\": \"Admin\"" +
                "}" +
                "]," +
                "\"status\": \"Active\"," +
                "\"createdDateUtc\": \"2017-08-18 12:00:00\"," +
                "\"createdBy\": \"Admin\"," +
                "\"lastModifiedDateUtc\": \"2017-08-18 12:00:00\"," +
                "\"lastModifiedBy\": \"Admin\"," +
                "\"inttraCompanyId\": \"871567\"" +
                "}";
        try {
            Map<String, Object> carrierDataResponseMap = getObjectMapper().readValue(responseJsonString, Map.class);
            carrierResponse.add(carrierDataResponseMap);
        } catch (IOException ex) {
            throw new RuntimeException("Test NVO initialization error.");
        }
        return carrierResponse;
    }

    private ServiceDiscoveryConfig buildCarrierDataResource() {
        ServiceDiscoveryConfig carrierResource = new ServiceDiscoveryConfig();
        carrierResource.setOwner("inttra");
        carrierResource.setType("carrierData");
        return carrierResource;
    }
}
