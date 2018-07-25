package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.config.ApiAggregationStrategy;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;

import java.util.List;
import java.util.Map;

import mockit.Deencapsulation;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;


/**
 * Test class for the CarrierApiBuilderService
 */
@RunWith(JMockit.class)
public class CarrierApiBuilderServiceTest {

    private CarrierApiBuilderServiceMockUp apiBuilderServiceMockUp;

    @Mocked
    private NetworkParticipantClient networkParticipantClient;

    @Mocked
    private ServiceLocator serviceLocator;

    @Mocked
    private ApiAggregationStrategy apiAggregationStrategy;

    private CarrierApiBuilderService apiBuilderService;

    @Before
    public void setUp() {
        apiBuilderServiceMockUp = new CarrierApiBuilderServiceMockUp();
        apiBuilderService = new CarrierApiBuilderService(networkParticipantClient, serviceLocator, apiAggregationStrategy);
    }

    /**
     * Test of test getApiServices method, of class CarrierApiBuilderService.
     * test getApiServices null filterMap
     */
    @Test
    public void testGetApiServicesNullFilterMap() {
        System.out.println("testGetApiServicesNullFilterMap");
        apiBuilderServiceMockUp.initializeGetApiServicesSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(apiBuilderService, "getApiServices",
                    new Class<?>[]{Map.class},
                    (Object) null);
        } catch (MercuryOSRequestException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorCode(), errorCode);
    }

    /**
     * Test of test getApiServices method, of class CarrierApiBuilderService.
     * test getApiServices success
     */
    @Test
    public void testGetApiServicesSuccess() {
        System.out.println("testGetApiServicesSuccess");
        apiBuilderServiceMockUp.initializeGetApiServicesSuccessMockUp();
        List<ServiceDiscoveryConfig> result = Deencapsulation.invoke(apiBuilderService, "getApiServices",
                new Class<?>[]{Map.class},
                apiBuilderServiceMockUp.populateDummyQueryParams());
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", result.get(0).getOwner());
    }

    /**
     * Test of test getApiServices method, of class CarrierApiBuilderService.
     * test getApiServices null all requestedScacCodes null
     */
    @Test
    public void testGetApiServicesNullAllRequestedScacNull() {
        System.out.println("testGetApiServicesNullAllRequestedScacNull");
        apiBuilderServiceMockUp.initializeGetApiServicesResolveRequestedScacCodesNullMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(apiBuilderService, "getApiServices",
                    new Class<?>[]{Map.class},
                    (Object) null);
        } catch (MercuryOSRequestException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorCode(), errorCode);
    }

    /**
     * Test of test getApiServices method, of class CarrierApiBuilderService.
     * test getApiServices null carrierResources
     */
    @Test
    public void testGetApiServicesNullCarrierResourceRequestedScacNull() {
        System.out.println("testGetApiServicesNullCarrierResourceRequestedScacNull");
        apiBuilderServiceMockUp.initializeGetApiServicesResolveRequestedScacCodesNullMockUp();
        List<ServiceDiscoveryConfig> result = Deencapsulation.invoke(apiBuilderService, "getApiServices",
                new Class<?>[]{Map.class},
                apiBuilderServiceMockUp.populateDummyQueryParams());
        Assert.assertEquals("Expected null result ", null, result);
    }

    /**
     * Test of test getApiServices method, of class CarrierApiBuilderService.
     * test getApiServices success and requestedScacCodes exception
     */
    @Test
    public void testGetApiServicesSuccessRequestedScacException() {
        System.out.println("testGetApiServicesSuccessRequestedScacException");
        apiBuilderServiceMockUp.initializeGetApiServicesResolveRequestedScacExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(apiBuilderService, "getApiServices",
                    new Class<?>[]{Map.class},
                    apiBuilderServiceMockUp.populateDummyQueryParams());
        } catch (MercuryUuidException mux) {
            errorCode = mux.getErrorCode();
        }
        MercuryUuidException mex = new MercuryUuidException();
        Assert.assertEquals("Expected exception type default uuid exception", mex.getErrorCode(), errorCode);
    }

    /**
     * Test of test getApiServices method, of class CarrierApiBuilderService.
     * test getApiServices null all and requestedScacCodes exception
     */
    @Test
    public void testGetApiServicesNullAllRequestedScacException() {
        System.out.println("testGetApiServicesSuccessRequestedScacException");
        apiBuilderServiceMockUp.initializeGetApiServicesResolveRequestedScacExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(apiBuilderService, "getApiServices",
                    new Class<?>[]{Map.class},
                    (Object) null);
        } catch (MercuryOSRequestException mex) {
            errorCode = mex.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM.getErrorCode(), errorCode);
    }

    @Test
    public void testGetApiServicesDuplicateCarrierIdSuccess() {
        System.out.println("testGetApiServicesDuplicateCarrierIdSuccess");
        apiBuilderServiceMockUp.initializeGetApiServicesResolveDuplicateCarrierIdMockUp();
        List<ServiceDiscoveryConfig> apiServices = Deencapsulation.invoke(apiBuilderService, "getApiServices",
                new Class<?>[]{Map.class},
                apiBuilderServiceMockUp.populateDummyQueryParams());

        Assert.assertEquals("Expected CarrierDataMap to be empty", 0, apiServices.get(0).getCarrierDataMapping().size());
    }
}
