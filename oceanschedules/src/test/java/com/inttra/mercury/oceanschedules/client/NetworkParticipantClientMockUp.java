package com.inttra.mercury.oceanschedules.client;

import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.oceanschedules.client.inttraNetworkServices.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.NetworkParticipant;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;

import java.io.IOException;
import java.util.*;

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
            List<CarrierData> buildCarrierData(List<NetworkParticipant> networkParticipants) {
                return getCarrierDataList();
            }
            @Mock
            List<CarrierData> getAllCarrierData() {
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
            List<CarrierData> buildCarrierData(List<NetworkParticipant> networkParticipants) {
                return getCarrierDataList();
            }
            @Mock
            List<CarrierData> getAllCarrierData() {
                return null;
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
            List<CarrierData> buildCarrierData(List<NetworkParticipant> networkParticipants) {
                return getCarrierDataList();
            }
            @Mock
            List<CarrierData> getAllCarrierData() {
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
            List<CarrierData> buildCarrierData(List<NetworkParticipant> networkParticipants) {
                return null;
            }
        };
    }
    
    public void initializeBuildCarrierDataSuccessMockUp() {
        new MockUp<NetworkParticipantClient>() {
            @Mock
            CarrierData mapCarrierData(NetworkParticipant networkParticipant) {
                return getCarrierDataList().get(0);
            }
            @Mock
            List<CarrierData> getAllCarrierData() {
                return getCarrierDataList();
            }
        };
    }
    
    public void initializeBuildCarrierDataMapNullCarrierDataMockUp() {
        new MockUp<NetworkParticipantClient>() {
            @Mock
            CarrierData mapCarrierData(NetworkParticipant networkParticipant) {
                return null;
            }
        };
    }
    
    public void initializeBuildCarrierDataMapCarrierDataExceptionMockUp() {
        new MockUp<NetworkParticipantClient>() {
            @Mock
            CarrierData mapCarrierData(NetworkParticipant networkParticipant) {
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
        new MockUp<NetworkParticipantServiceImpl>() {
            @Mock
            Optional<List<NetworkParticipant>> getByNetworkFunctionCode(String networkFunctionCode) {
                return Optional.of(buildCarrierDataResponseList());
            }
        };
    }

    private List<NetworkParticipant> buildCarrierDataResponseList() {
        List<NetworkParticipant> carrierResponse = new ArrayList<>();
        NetworkParticipant carrierData = new NetworkParticipant();
        carrierData.setId(53);
        carrierData.setGlobalId("3");
        carrierData.setName("HAMBURG SUD");
        carrierResponse.add(carrierData);
        return carrierResponse;
    }

    private List<NetworkParticipant> buildNVOCarrierResponseList() {
        List<NetworkParticipant> carrierResponse = new ArrayList<>();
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
            NetworkParticipant carrierDataResponseMap = getObjectMapper().readValue(responseJsonString, NetworkParticipant.class);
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
