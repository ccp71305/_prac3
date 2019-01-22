package com.inttra.mercury.oceanschedules.client;

import com.inttra.mercury.oceanschedules.client.inttraNetworkServices.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.NetworkParticipant;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import mockit.Deencapsulation;
import mockit.Mocked;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

/**
 * test class for CarrierDataService
 */
public class NetworkParticipantClientTest {

    private final NetworkParticipantClientMockUp carrierDataServiceMockUp =
            new NetworkParticipantClientMockUp();

    private NetworkParticipantClient carrierDataService;

    private List<NetworkParticipant> carrierDataResponseList;

    @Mocked
    private OceanSchedulesRestExchangeService restExchangeService;

    @Mocked
    private ServiceLocator serviceLocator;

    @Mocked
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;

    public NetworkParticipantClientTest() {
    }

    @Before
    public void setUp() {
        carrierDataService = new NetworkParticipantClient(networkParticipantServiceImpl);
        carrierDataResponseList = new ArrayList<>();
        loadCarrierData();
    }

    /**
     * Test of getCarrierDataByScacs method, of class CarrierDataService. null requested scac list
     */
    @Test
    public void testGetCarrierDataByScacsNullRequestedScacList() {
        System.out.println("testGetCarrierDataByScacsNullRequestedScacList");
        carrierDataServiceMockUp.initializeGetCarrierDataByScacsSuccessMockUp();
        List<String> scacList = null;
        List<CarrierData> result = carrierDataService.getCarrierDataByScacs(scacList);
        if (null == result) {
            Assert.fail("Result should not be null");
        } else {
            Assert.assertEquals("Expected result is empty", 0, result.size());
        }
    }

    /**
     * Test of getCarrierDataByScacs method, of class CarrierDataService. empty requested scac list
     */
    @Test
    public void testGetCarrierDataByScacsEmptyRequestedScacList() {
        System.out.println("testGetCarrierDataByScacsEmptyRequestedScacList");
        carrierDataServiceMockUp.initializeGetCarrierDataByScacsSuccessMockUp();
        List<String> scacList = new ArrayList<>();
        List<CarrierData> result = carrierDataService.getCarrierDataByScacs(scacList);
        if (null == result) {
            Assert.fail("Result should not be null");
        } else {
            Assert.assertEquals("Expected result is empty", 0, result.size());
        }
    }

    /**
     * Test of getCarrierDataByScacs method, of class CarrierDataService. success
     */
    @Test
    public void testGetCarrierDataByScacsSuccess() {
        System.out.println("testGetCarrierDataByScacsSuccess");
        carrierDataServiceMockUp.initializeGetCarrierDataByScacsSuccessMockUp();
        List<String> scacList = new ArrayList<>();
        scacList.add("scac1001");
        List<CarrierData> result = carrierDataService.getCarrierDataByScacs(scacList);
        if (null == result || result.isEmpty()) {
            Assert.fail("Missing filtered carrier data for scac1001.");
        } else {
            Assert.assertEquals("Expected scacCode in result = scac1001", "scac1001", result.get(0).
                    getScacCode());
        }
    }

    /**
     * Test of getCarrierDataByScacs method, of class CarrierDataService. null requested scac list,
     * carrier data resource null
     */
    @Test
    public void testGetCarrierDataByScacsNullRequestedScacListNullCarrierResource() {
        System.out.println("testGetCarrierDataByScacsNullRequestedScacListNullCarrierResource");
        carrierDataServiceMockUp.initializeGetCarrierDataByScacsCarrierDataResourceNullMockUp();
        List<String> scacList = null;
        List<CarrierData> result = carrierDataService.getCarrierDataByScacs(scacList);
        if (null == result) {
            Assert.fail("Result should not be null");
        } else {
            Assert.assertEquals("Expected result is empty", 0, result.size());
        }
    }

    /**
     * Test of getCarrierDataByScacs method, of class CarrierDataService. empty requested scac list,
     * carrier data resource null
     */
    @Test
    public void testGetCarrierDataByScacsEmptyRequestedScacListNullCarrierResource() {
        System.out.println("testGetCarrierDataByScacsEmptyRequestedScacListNullCarrierResource");
        carrierDataServiceMockUp.initializeGetCarrierDataByScacsCarrierDataResourceNullMockUp();
        List<String> scacList = new ArrayList<>();
        int errorCode = 999999999;
        try {
            carrierDataService.getCarrierDataByScacs(scacList);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type NO_CARRIER_DATA_FOUND ",
                MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of getCarrierDataByScacs method, of class CarrierDataService. success, carrier data
     * resource null
     */
    @Test
    public void testGetCarrierDataByScacsSuccessNullCarrierResource() {
        System.out.println("testGetCarrierDataByScacsSuccessNullCarrierResource");
        carrierDataServiceMockUp.initializeGetCarrierDataByScacsCarrierDataResourceNullMockUp();
        List<String> scacList = new ArrayList<>();
        scacList.add("scac1001");
        int errorCode = 999999999;
        try {
            carrierDataService.getCarrierDataByScacs(scacList);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type NO_CARRIER_DATA_FOUND ",
                MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of getCarrierDataByScacs method, of class CarrierDataService. null requested scac list,
     * rest response null
     */
    @Test
    public void testGetCarrierDataByScacsNullRequestedScacListNullRestResponse() {
        System.out.println("testGetCarrierDataByScacsNullRequestedScacListNullRestResponse");
        carrierDataServiceMockUp.initializeGetCarrierDataByScacsRestResponseNullMockUp();
        List<String> scacList = null;
        List<CarrierData> result = carrierDataService.getCarrierDataByScacs(scacList);
        if (null == result) {
            Assert.fail("Result should not be null");
        } else {
            Assert.assertEquals("Expected result is empty", 0, result.size());
        }
    }

    /**
     * Test of getCarrierDataByScacs method, of class CarrierDataService. empty requested scac list,
     * rest response null
     */
    @Test
    public void testGetCarrierDataByScacsEmptyRequestedScacListNullRestResponse() {
        System.out.println("testGetCarrierDataByScacsEmptyRequestedScacListNullRestResponse");
        carrierDataServiceMockUp.initializeGetCarrierDataByScacsRestResponseNullMockUp();
        List<String> scacList = new ArrayList<>();
        List<CarrierData> result = carrierDataService.getCarrierDataByScacs(scacList);
        if (null == result) {
            Assert.fail("Result should not be null");
        } else {
            Assert.assertEquals("Expected result is empty", 0, result.size());
        }
    }

    /**
     * Test of getCarrierDataByScacs method, of class CarrierDataService. success, rest response
     * null
     */
    @Test
    public void testGetCarrierDataByScacsSuccessNullRestResponse() {
        System.out.println("testGetCarrierDataByScacsSuccessNullRestResponse");
        carrierDataServiceMockUp.initializeGetCarrierDataByScacsRestResponseNullMockUp();
        List<String> scacList = new ArrayList<>();
        scacList.add("scac1001");
        List<CarrierData> result = carrierDataService.getCarrierDataByScacs(scacList);
        if (null == result || result.isEmpty()) {
            Assert.fail("Missing filtered carrier data for scac1001.");
        } else {
            Assert.assertEquals("Expected scacCode in result = scac1001", "scac1001", result.get(0).
                    getScacCode());
        }
    }

    /**
     * Test of getCarrierDataByScacs method, of class CarrierDataService. null requested scac list,
     * null carrier data
     */
    @Test
    public void testGetCarrierDataByScacsNullRequestedScacListNullCarrierData() {
        System.out.println("testGetCarrierDataByScacsNullRequestedScacListNullCarrierData");
        carrierDataServiceMockUp.initializeGetCarrierDataByScacsCarrierDataNullMockUp();
        List<String> scacList = null;
        List<CarrierData> result = carrierDataService.getCarrierDataByScacs(scacList);
        if (null == result) {
            Assert.fail("Result should not be null");
        } else {
            Assert.assertEquals("Expected result is empty", 0, result.size());
        }
    }

    /**
     * Test of getCarrierDataByScacs method, of class CarrierDataService. empty requested scac list,
     * null carrier data
     */
    @Test
    public void testGetCarrierDataByScacsEmptyRequestedScacListNullCarrierData() {
        System.out.println("testGetCarrierDataByScacsEmptyRequestedScacListNullCarrierData");
        carrierDataServiceMockUp.initializeGetCarrierDataByScacsCarrierDataNullMockUp();
        List<String> scacList = new ArrayList<>();
        int errorCode = 999999999;
        try {
            carrierDataService.getCarrierDataByScacs(scacList);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type NO_CARRIER_DATA_FOUND ",
                MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND.getErrorCode(),
                errorCode);
    }

    /**
     * Test of getCarrierDataByScacs method, of class CarrierDataService. success, null carrier data
     */
    @Test
    public void testGetCarrierDataByScacsSuccessNullCarrierData() {
        System.out.println("testGetCarrierDataByScacsSuccessNullCarrierData");
        carrierDataServiceMockUp.initializeGetCarrierDataByScacsCarrierDataNullMockUp();
        List<String> scacList = new ArrayList<>();
        scacList.add("scac1001");
        int errorCode = 999999999;
        try {
            carrierDataService.getCarrierDataByScacs(scacList);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type NO_CARRIER_DATA_FOUND ",
                MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND.getErrorCode(),
                errorCode);
    }

    /**
     * Test of buildCarrierData method, of class CarrierDataService. null carrierDataMap
     */
    @Test
    public void testBuildCarrierDataNull() {
        System.out.println("testBuildCarrierDataNull");
        carrierDataServiceMockUp.initializeBuildCarrierDataSuccessMockUp();
        List<CarrierData> result = Deencapsulation.invoke(carrierDataService, "buildCarrierData",
                new Class<?>[]{List.class},
                (Object) null);
        Assert.assertEquals("Expected null result ", null, result);
    }

    /**
     * Test of buildCarrierData method, of class CarrierDataService. empty carrierDataMap
     */
    @Test
    public void testBuildCarrierDataEmpty() {
        System.out.println("testBuildCarrierDataEmpty");
        List<Map> carrierDataMap = new ArrayList<>();
        carrierDataServiceMockUp.initializeBuildCarrierDataSuccessMockUp();
        List<CarrierData> result = Deencapsulation.invoke(carrierDataService, "buildCarrierData",
                new Class<?>[]{List.class},
                carrierDataMap);
        Assert.assertEquals("Expected empty result ", 0, result.size());
    }

    /**
     * Test of buildCarrierData method, of class CarrierDataService. empty carrierDataMap
     */
    @Test
    public void testBuildCarrierDataSuccess() {
        System.out.println("testBuildCarrierDataSuccess");
        carrierDataServiceMockUp.initializeBuildCarrierDataSuccessMockUp();
        List<CarrierData> result = Deencapsulation.invoke(carrierDataService, "buildCarrierData",
                new Class<?>[]{List.class},
                carrierDataResponseList);
        Assert.assertEquals("Expected result carrierId = myCarrierId ", "myCarrierId",
                result.get(0).getCarrierId());
    }

    /**
     * Test of buildCarrierData method, of class CarrierDataService. null carrierDataMap, null
     * carrierData
     */
    @Test
    public void testBuildCarrierDataNullCarrierDataNull() {
        System.out.println("testBuildCarrierDataNullCarrierDataNull");
        carrierDataServiceMockUp.initializeBuildCarrierDataMapNullCarrierDataMockUp();
        List<CarrierData> result = Deencapsulation.invoke(carrierDataService, "buildCarrierData",
                new Class<?>[]{List.class},
                (Object) null);
        Assert.assertEquals("Expected null result ", null, result);
    }

    /**
     * Test of buildCarrierData method, of class CarrierDataService. empty carrierDataMap, null
     * carrierData
     */
    @Test
    public void testBuildCarrierDataEmptyCarrierDataNull() {
        System.out.println("testBuildCarrierDataEmptyCarrierDataNull");
        List<Map> carrierDataMap = new ArrayList<>();
        carrierDataServiceMockUp.initializeBuildCarrierDataMapNullCarrierDataMockUp();
        List<CarrierData> result = Deencapsulation.invoke(carrierDataService, "buildCarrierData",
                new Class<?>[]{List.class},
                carrierDataMap);
        Assert.assertEquals("Expected empty result ", 0, result.size());
    }

    /**
     * Test of buildCarrierData method, of class CarrierDataService. empty carrierDataMap, null
     * carrierData
     */
    @Test
    public void testBuildCarrierDataSuccessCarrierDataNull() {
        System.out.println("testBuildCarrierDataSuccessCarrierDataNull");
        carrierDataServiceMockUp.initializeBuildCarrierDataMapNullCarrierDataMockUp();
        List<CarrierData> result = Deencapsulation.invoke(carrierDataService, "buildCarrierData",
                new Class<?>[]{List.class},
                carrierDataResponseList);
        Assert.assertEquals("Expected result size = 0 ", 0, result.size());
    }

    /**
     * Test of buildCarrierData method, of class CarrierDataService. null carrierDataMap,
     * carrierData exception
     */
    @Test
    public void testBuildCarrierDataNullCarrierDataException() {
        System.out.println("testBuildCarrierDataNullCarrierDataException");
        carrierDataServiceMockUp.initializeBuildCarrierDataMapCarrierDataExceptionMockUp();
        List<CarrierData> result = Deencapsulation.invoke(carrierDataService, "buildCarrierData",
                new Class<?>[]{List.class},
                (Object) null);
        Assert.assertEquals("Expected null result ", null, result);
    }

    /**
     * Test of buildCarrierData method, of class CarrierDataService. empty carrierDataMap,
     * carrierData exception
     */
    @Test
    public void testBuildCarrierDataEmptyCarrierDataException() {
        System.out.println("testBuildCarrierDataEmptyCarrierDataException");
        List<Map> carrierDataMap = new ArrayList<>();
        carrierDataServiceMockUp.initializeBuildCarrierDataMapCarrierDataExceptionMockUp();
        List<CarrierData> result = Deencapsulation.invoke(carrierDataService, "buildCarrierData",
                new Class<?>[]{List.class},
                carrierDataMap);
        Assert.assertEquals("Expected empty result ", 0, result.size());
    }

    /**
     * Test of buildCarrierData method, of class CarrierDataService. empty carrierDataMap,
     * carrierData exception
     */
    @Test
    public void testBuildCarrierDataSuccessCarrierDataException() {
        System.out.println("testBuildCarrierDataSuccessCarrierDataException");
        carrierDataServiceMockUp.initializeBuildCarrierDataMapCarrierDataExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(carrierDataService, "buildCarrierData",
                    new Class<?>[]{List.class},
                    carrierDataResponseList);
        } catch (MercuryOSServiceException ex) {
            errorCode = ex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type GENERIC_SERVICE_EXCEPTION ",
                MercuryOSServiceException.MER_OSSVC_EX.GENERIC_SERVICE_EXCEPTION.getErrorCode(),
                errorCode);
    }

    /**
     * Test of mapRequestParamsToCarrierQueryParams method, of class CarrierDataService. null
     * carrierMap
     */
    @Test
    public void testMapCarrierDataNullCarrierMap() {
        System.out.println("testMapCarrierDataNullCarrierMap");
        CarrierData result = Deencapsulation.invoke(carrierDataService, "mapCarrierData",
                new Class<?>[]{NetworkParticipant.class},
                (Object) null);
        Assert.assertEquals("Expected result = null ", null, result);
    }

    /**
     * Test of mapRequestParamsToCarrierQueryParams method, of class CarrierDataService. empty
     * carrierMap, (carrierId mapping)
     */
    @Test
    public void testMapCarrierDataEmptyCarrierMapCarrierIdMapping() {
        System.out.println("testMapCarrierDataEmptyCarrierMapCarrierIdMapping");
        NetworkParticipant carrierMap = new NetworkParticipant();
        CarrierData result = Deencapsulation.invoke(carrierDataService, "mapCarrierData",
                new Class<?>[]{NetworkParticipant.class},
                carrierMap);
        Assert.assertEquals("Expected empty carrier id mapping ", null, result.getCarrierId());
    }

    /**
     * Test of mapRequestParamsToCarrierQueryParams method, of class CarrierDataService. empty
     * carrierMap, (companyName mapping)
     */
    @Test
    public void testMapCarrierDataEmptyCarrierMapCompanyNameMapping() {
        System.out.println("testMapCarrierDataEmptyCarrierMapCompanyNameMapping");
        NetworkParticipant carrierMap = new NetworkParticipant();
        CarrierData result = Deencapsulation.invoke(carrierDataService, "mapCarrierData",
                new Class<?>[]{NetworkParticipant.class},
                carrierMap);
        Assert.assertEquals("Expected empty carrier companyName mapping ", null, result.
                getCarrierName());
    }

    /**
     * Test of mapRequestParamsToCarrierQueryParams method, of class CarrierDataService. empty
     * carrierMap, (globalId mapping)
     */
    @Test
    public void testMapCarrierDataEmptyCarrierMapGlobalIdMapping() {
        System.out.println("testMapCarrierDataEmptyCarrierMapGlobalIdMapping");
        NetworkParticipant carrierMap = new NetworkParticipant();
        CarrierData result = Deencapsulation.invoke(carrierDataService, "mapCarrierData",
                new Class<?>[]{NetworkParticipant.class},
                carrierMap);
        Assert.assertEquals("Expected empty carrier globalId mapping ", null, result.getGlobalId());
    }

    /**
     * Test of mapRequestParamsToCarrierQueryParams method, of class CarrierDataService. empty
     * carrierMap, (id mapping)
     */
    @Test
    public void testMapCarrierDataEmptyCarrierMapIdMapping() {
        System.out.println("testMapCarrierDataEmptyCarrierMapIdMapping");
        NetworkParticipant carrierMap = new NetworkParticipant();
        CarrierData result = Deencapsulation.invoke(carrierDataService, "mapCarrierData",
                new Class<?>[]{NetworkParticipant.class},
                carrierMap);
        Assert.assertEquals("Expected empty id mapping ", 0, result.getId());
    }

    /**
     * Test of mapRequestParamsToCarrierQueryParams method, of class CarrierDataService. empty
     * carrierMap, (inttraCompanyId mapping)
     */
    @Test
    public void testMapCarrierDataEmptyCarrierMapInttraCompanyIdMapping() {
        System.out.println("testMapCarrierDataEmptyCarrierMapInttraCompanyIdMapping");
        NetworkParticipant carrierMap = new NetworkParticipant();
        CarrierData result = Deencapsulation.invoke(carrierDataService, "mapCarrierData",
                new Class<?>[]{NetworkParticipant.class},
                carrierMap);
        Assert.assertEquals("Expected empty carrier inttraCompanyId mapping ", null, result.
                getInttraCompanyId());
    }

    /**
     * Test of mapRequestParamsToCarrierQueryParams method, of class CarrierDataService. empty
     * carrierMap, (scacCode mapping)
     */
    @Test
    public void testMapCarrierDataEmptyCarrierMapScacCodeMapping() {
        System.out.println("testMapCarrierDataEmptyCarrierMapScacCodeMapping");
        NetworkParticipant carrierMap = new NetworkParticipant();
        CarrierData result = Deencapsulation.invoke(carrierDataService, "mapCarrierData",
                new Class<?>[]{NetworkParticipant.class},
                carrierMap);
        Assert.assertEquals("Expected empty carrier scacCode mapping ", null, result.getScacCode());
    }

    /**
     * Test of mapRequestParamsToCarrierQueryParams method, of class CarrierDataService. success
     */
    @Test
    public void testMapCarrierDataSuccess() {
        System.out.println("testMapCarrierDataSuccess");
        CarrierData result = Deencapsulation.invoke(carrierDataService, "mapCarrierData",
                new Class<?>[]{NetworkParticipant.class},
                carrierDataResponseList.get(0));
        Assert.assertEquals("Expected result with carrierId = 3", "3", result.getCarrierId());
    }

    /**
     * Test of getAllCarrierData method, of class NetworkParticipantClient. success
     * The static variable NETWORK_FUNCTION_CODE was added to NetworkParticipantClient class
     * to ensure any call to the Network Participant API has a networkFunctionCode query parameter.
     * The values for this parameter are provided by the CarrierNetworkFunctionCode enum
     * (instead of using the hard coded value in the YAML configuration file).
     *
     * When getAllCarrierData() is invoked, it should make a call to the Network Participant API
     * with each value in the CarrierNetworkFunctionCode enum (namely Carrier_VO and Carrier_NVO).
     * By mocking the Network Participant API response, I can test that the getAllCarrierData() is making
     * two calls one for Carrier_VO and the other for Carrier_NVO.
     * Since each response will contain only one carrier, then there should be a total of two carriers.
     */
    @Test
    public void testGetAllCarrierDataSuccess() {
        carrierDataServiceMockUp.initializeGetAllCarrierDataMockUp();
        List<CarrierData> result = Deencapsulation.invoke(carrierDataService, "getAllCarrierData");
        Assert.assertEquals("Expected 2 carriers to be returned", 2, result.size());
    }

    private void loadCarrierData() {
        String responseJsonString = "{" +
                "\"id\": 53," +
                "\"type\": \"CARRIER_VO\"," +
                "\"globalId\": \"3\"," +
                "\"name\": \"HAMBURG SÜD\"," +
                "\"address\": []," +
                "\"identifier\": [" +
                "{" +
                "\"id\": 40," +
                "\"type\": \"inttraCompanyId\"," +
                "\"value\": \"800,002\"," +
                "\"effectiveFromUtc\": \"2017-05-01 05:30:00\"," +
                "\"effectiveUntilUtc\": \"2040-05-01 05:00:00\"," +
                "\"createdDateUtc\": \"2017-05-01 19:26:12\"," +
                "\"createdBy\": \"Admin\"," +
                "\"lastModifiedDateUtc\": \"2017-05-15 19:49:25\"," +
                "\"lastModifiedBy\": \"Admin\"" +
                "}," +
                "{" +
                "\"id\": 67," +
                "\"type\": \"carrierId\"," +
                "\"value\": \"3\"," +
                "\"effectiveFromUtc\": \"2017-05-01 05:30:00\"," +
                "\"effectiveUntilUtc\": \"2040-05-01 05:00:00\"," +
                "\"createdDateUtc\": \"2017-05-15 19:49:24\"," +
                "\"createdBy\": \"Admin\"," +
                "\"lastModifiedDateUtc\": \"2017-05-15 19:49:24\"," +
                "\"lastModifiedBy\": \"Admin\"" +
                "}," +
                "{" +
                "\"id\": 68," +
                "\"type\": \"scacCode\"," +
                "\"value\": \"SUDU\"," +
                "\"effectiveFromUtc\": \"2017-05-01 05:30:00\"," +
                "\"effectiveUntilUtc\": \"2040-05-01 05:00:00\"," +
                "\"createdDateUtc\": \"2017-05-15 19:49:24\"," +
                "\"createdBy\": \"Admin\"," +
                "\"lastModifiedDateUtc\": \"2017-05-15 19:49:24\"," +
                "\"lastModifiedBy\": \"Admin\"" +
                "}" +
                "]," +
                "\"networkFunction\": [" +
                "{" +
                "\"id\": 13," +
                "\"functionCode\": \"Carrier_VO\"," +
                "\"createdDateUtc\": \"2017-05-01 19:26:12\"," +
                "\"createdBy\": \"Admin\"," +
                "\"lastModifiedDateUtc\": \"2017-05-15 19:49:24\"," +
                "\"lastModifiedBy\": \"Admin\"" +
                "}" +
                "]," +
                "\"status\": \"Active\"," +
                "\"statusDateUtc\": \"2017-05-01 05:30:00\"," +
                "\"createdDateUtc\": \"2017-05-01 19:26:12\"," +
                "\"createdBy\": \"Admin\"," +
                "\"lastModifiedDateUtc\": \"2017-05-15 19:49:25\"," +
                "\"lastModifiedBy\": \"Admin\"" +
                "}";
        try {
            NetworkParticipant carrierDataResponseMap = carrierDataServiceMockUp.getObjectMapper().
                    readValue(responseJsonString, NetworkParticipant.class);
            carrierDataResponseList.add(carrierDataResponseMap);
        } catch (IOException ex) {
            throw new RuntimeException("Test initialization error.");
        }

    }
}
