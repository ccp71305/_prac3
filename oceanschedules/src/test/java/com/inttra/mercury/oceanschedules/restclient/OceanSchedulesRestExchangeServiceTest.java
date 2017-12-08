package com.inttra.mercury.oceanschedules.restclient;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.HttpMethod;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Unit tests for the OceanSchedulesRestExchangeService class
 *
 */
@RunWith(JMockit.class)
public class OceanSchedulesRestExchangeServiceTest {

    private final Client client;

    private final OceanSchedulesRestExchangeService restExchangeService;

    private final AuthorizationService authorizationService;

    private final ServiceLocator serviceLocator;

    private final OceanSchedulesRestExchangeServiceMockUp restClientMockUpHelper;

    public OceanSchedulesRestExchangeServiceTest() {
        client = ClientBuilder.newClient();
        restClientMockUpHelper = new OceanSchedulesRestExchangeServiceMockUp(client);
        serviceLocator = new ServiceLocator(restClientMockUpHelper.getConfig());
        authorizationService = new AuthorizationService(serviceLocator);
        restExchangeService = new OceanSchedulesRestExchangeService(client, authorizationService,
                restClientMockUpHelper.getConfig());
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. test
     * doPerformRestRequest null serviceDiscoveryConfig
     */
    @Test
    public void testDoPerformRestRequestNullSvcDisc() {
        System.out.println("testDoPerformRestRequestNullSvcDisc");
        restClientMockUpHelper.initializeDoPerformRestRequestNullWebTargetMockUp();
        int errorCode = 999999999;
        try {
            restExchangeService.exchange(null, Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. test
     * doPerformRestRequest success null webTarget
     */
    @Test
    public void testDoPerformRestRequestSuccessNullWebTarget() {
        System.out.println("testDoPerformRestRequestSuccessNullWebTarget");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        restClientMockUpHelper.initializeDoPerformRestRequestNullWebTargetMockUp();
        int errorCode = 999999999;
        try {
            restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_WEBTARGET_BUILD_FAILURE.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. test
     * doPerformRestRequest null serviceDiscoveryConfig with buildBaseUrl returns object
     */
    @Test
    public void testDoPerformRestRequestNullSvcDiscBaseUrlNull() {
        System.out.println("testDoPerformRestRequestNullSvcDisc");
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            restExchangeService.exchange(null, Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. null
     * response class GET request
     */
    @Test
    public void testDoPerformRestRequestNullResponseClassGET() {
        System.out.println("testDoPerformRestRequestNullResponseClassGET");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.GET);
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            restExchangeService.exchange(serviceDiscoveryConfig, null);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. null
     * response class POST request
     */
    @Test
    public void testDoPerformRestRequestNullResponseClassPOST() {
        System.out.println("testDoPerformRestRequestNullResponseClassPOST");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.POST);
        serviceDiscoveryConfig.setPayload("payload");
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            restExchangeService.exchange(serviceDiscoveryConfig, null);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. null
     * response class PUT request
     */
    @Test
    public void testDoPerformRestRequestNullResponseClassPUT() {
        System.out.println("testDoPerformRestRequestNullResponseClassPUT");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.PUT);
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            restExchangeService.exchange(serviceDiscoveryConfig, null);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. null
     * response class DELETE request
     */
    @Test
    public void testDoPerformRestRequestNullResponseClassDELETE() {
        System.out.println("testDoPerformRestRequestNullServiceDiscoveryConfig");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.DELETE);
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            restExchangeService.exchange(serviceDiscoveryConfig, null);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. null
     * handleRestRequest
     */
    @Test
    public void testDoPerformRestRequestSuccessNullHandle() {
        System.out.println("testDoPerformRestRequestSuccessNullHandle");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.DELETE);
        restClientMockUpHelper.initializeDoPerformRestRequestNullHandleMockUp();
        List<Map> result = restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * buildWebTarget exception response
     */
    @Test
    public void testDoPerformRestRequestWebTargetExceptionResponse() {
        System.out.println("testDoPerformRestRequestHandleExceptionResponse");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.GET);
        restClientMockUpHelper.initializeDoPerformRestRequestExceptionWebTargetMockUp();
        int errorCode = 999999999;
        try {
            restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * handleRestRequest exception response
     */
    @Test
    public void testDoPerformRestRequestHandleExceptionResponse() {
        System.out.println("testDoPerformRestRequestHandleExceptionResponse");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.GET);
        restClientMockUpHelper.initializeDoPerformRestRequestExceptionHandleMockUp();
        int errorCode = 999999999;
        try {
            restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. null
     * responseClass POST request
     */
    @Test
    public void testDoPerformRestRequestNullPayloadPOST() {
        System.out.println("testDoPerformRestRequestNullResponseClassPOST");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.POST);
        serviceDiscoveryConfig.setPayload(null);
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> result = restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", result.get(0).
                get("scac"));
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. null
     * responseClass PUT request
     */
    @Test
    public void testDoPerformRestRequestNullPayloadPUT() {
        System.out.println("testDoPerformRestRequestNullPayloadPUT");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.PUT);
        serviceDiscoveryConfig.setPayload(null);
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> result = restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", result.get(0).
                get("scac"));
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. success get
     */
    @Test
    public void testDoPerformRestRequestSuccessGET() {
        System.out.println("testDoPerformRestRequestSuccessGET");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.GET);
        serviceDiscoveryConfig.setPayload(null);
        Schedule scheduleRTO = new Schedule();
        scheduleRTO.setScac("scac1001");
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> response = restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", response.
                get(0).get("scac"));
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. success post
     */
    @Test
    public void testDoPerformRestRequestSuccessPOST() {
        System.out.println("testDoPerformRestRequestSuccessPOST");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.POST);
        serviceDiscoveryConfig.setPayload("payload");
        Schedule scheduleRTO = new Schedule();
        scheduleRTO.setScac("scac1001");
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> response = restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", response.
                get(0).get("scac"));
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. success put
     */
    @Test
    public void testDoPerformRestRequestSuccessPUT() {
        System.out.println("testDoPerformRestRequestSuccessPUT");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.PUT);
        serviceDiscoveryConfig.setPayload("payload");
        Schedule scheduleRTO = new Schedule();
        scheduleRTO.setScac("scac1001");
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> response = restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", response.
                get(0).get("scac"));
    }

    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService. success
     * delete
     */
    @Test
    public void testDoPerformRestRequestSuccessDELETE() {
        System.out.println("testDoPerformRestRequestSuccessDELETE");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.GET);
        serviceDiscoveryConfig.setPayload(null);
        Schedule scheduleRTO = new Schedule();
        scheduleRTO.setScac("scac1001");
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> response = restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", response.
                get(0).get("scac"));
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget null serviceDiscoveryConfig
     */
    @Test
    public void testbuildWebTargetNullServiceDiscoveryConfig() {
        System.out.println("testbuildWebTargetNullServiceDiscoveryConfig");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                ServiceDiscoveryConfig.class);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget Success
     */
    @Test
    public void testbuildWebTargetRequiredSuccess() {
        System.out.println("testbuildWebTargetRequiredSuccess");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setPath(null);
        serviceDiscoveryConfig.setOwner(null);
        serviceDiscoveryConfig.setMethod(null);
        serviceDiscoveryConfig.setType(null);
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                serviceDiscoveryConfig);
        Assert.assertEquals("Expected formed url ",
                "http://www.inttra-api.na:9990/mercury/oceanschedules/api", webTarget.getUri().
                        toString());
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget protocol only
     */
    @Test
    public void testbuildWebTargetProtocolOnly() {
        System.out.println("testbuildWebTargetProtocolOnly");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setProtocol("http");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget domain only
     */
    @Test
    public void testbuildWebTargetDomainOnly() {
        System.out.println("testbuildWebTargetDomainOnly");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setDomain("www.inttra-api.na");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget port only
     */
    @Test
    public void testbuildWebTargetPortOnly() {
        System.out.println("testbuildWebTargetPortOnly");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setPort("9990");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget baseUri only
     */
    @Test
    public void testbuildWebTargetBaseUriOnly() {
        System.out.println("testbuildWebTargetBaseUriOnly");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget all values Success
     */
    @Test
    public void testbuildWebTargetAllValuesSuccess() {
        System.out.println("testbuildBaseUrlAllValuesSuccess");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                serviceDiscoveryConfig);
        Assert.assertEquals("Expected formed url ",
                "http://www.inttra-api.na:9990/mercury/oceanschedules/api/schedule", webTarget.
                        getUri().toASCIIString());
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget baseUri plus domain
     */
    @Test
    public void testbuildWebTargetBaseUriPlusDomain() {
        System.out.println("testbuildWebTargetBaseUriPlusDomain");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setDomain("www.inttra-api.na");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget baseUri plus port
     */
    @Test
    public void testbuildWebTargetBaseUriPlusPort() {
        System.out.println("testbuildWebTargetBaseUriPlusPort");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setPort("9990");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget baseUri plus path
     */
    @Test
    public void testbuildWebTargetBaseUriPlusPath() {
        System.out.println("testbuildWebTargetBaseUriPlusPath");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setPath("/schedule");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget baseUri plus method
     */
    @Test
    public void testbuildWebTargetBaseUriPlusMethod() {
        System.out.println("testbuildWebTargetBaseUriPlusMethod");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setMethod(HttpMethod.GET);
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget baseUri plus scac
     */
    @Test
    public void testbuildWebTargetBaseUriPlusScac() {
        System.out.println("testbuildWebTargetBaseUriPlusScac");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setOwner("scac1001");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }

    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService. test
     * buildWebTarget baseUri plus type
     */
    @Test
    public void testbuildWebTargetBaseUriPlusType() {
        System.out.println("testbuildWebTargetBaseUriPlusType");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setType("schedule");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget",
                serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest null values
     */
    @Test
    public void testHandleRestRequestNull() {
        System.out.println("testHandleRestRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest", String.class,
                    WebTarget.class, Map.class, String.class, Class.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest null http method
     */
    @Test
    public void testHandleRestRequestNullHttpMethod() {
        System.out.println("testHandleRestRequestNullHttpMethod");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                    new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class,
                        Class.class},
                    null, client.target("uri"), null, "payload", Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest null webTarget
     */
    @Test
    public void testHandleRestRequestNullWebTarget() {
        System.out.println("testHandleRestRequestNullWebTarget");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();

        List result = Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.GET, null, null, "payload", Map.class);
        Assert.assertEquals("Expected result returned ", restClientMockUpHelper.
                getDummyElasticScheduleList(), result);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest null responseClass
     */
    @Test
    public void testHandleRestRequestNullResponseClass() {
        System.out.println("testHandleRestRequestNullResponseClass");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List result = Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.GET, client.target("target"), null, "payload", null);
        Assert.assertEquals("Expected result returned ", restClientMockUpHelper.
                getDummyElasticScheduleList(), result);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest null http method plus null target
     */
    @Test
    public void testHandleRestRequestNullHttpMethodPlusNullTarget() {
        System.out.println("testHandleRestRequestNullHttpMethodPlusNullTarget");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                    new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class,
                        Class.class},
                    null, null, null, "payload", Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest null http method plus null responseClass
     */
    @Test
    public void testHandleRestRequestNullHttpMethodPlusNullResponseClass() {
        System.out.println("testHandleRestRequestNullHttpMethodPlusNullResponseClass");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                    new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class,
                        Class.class},
                    null, client.target("target"), null, "payload", null);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest null target plus null responseClass
     */
    @Test
    public void testHandleRestRequestNullTargetPlusNullResponseClass() {
        System.out.println("testHandleRestRequestNullTargetPlusNullResponseClass");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List result = Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.GET, null, null, "payload", null);
        Assert.assertNotEquals("Expected to find non null result", null, result);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest success all GET
     */
    @Test
    public void testHandleRestRequestSuccessAllGET() {
        System.out.println("testHandleRestRequestSuccessAllGET");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.GET, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected result returned ", restClientMockUpHelper.
                getDummyElasticScheduleList(), result);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest success all POST
     */
    @Test
    public void testHandleRestRequestSuccessAllPOST() {
        System.out.println("testHandleRestRequestSuccessAllPOST");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.POST, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected result returned ", restClientMockUpHelper.
                getDummyElasticScheduleList(), result);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest success all PUT
     */
    @Test
    public void testHandleRestRequestSuccessAllPUT() {
        System.out.println("testHandleRestRequestSuccessAllPUT");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.PUT, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected result returned ", restClientMockUpHelper.
                getDummyElasticScheduleList(), result);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest success all DELETE
     */
    @Test
    public void testHandleRestRequestSuccessAllDELETE() {
        System.out.println("testHandleRestRequestSuccessAllDELETE");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.DELETE, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected null result returned ", null, result);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest handleGetRequest exception
     */
    @Test
    public void testHandleRestRequestHandleGetRequestException() {
        System.out.println("testHandleRestRequestHandleGetRequestException");
        restClientMockUpHelper.initializeHandleRestRequestHandleExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                    new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class,
                        Class.class},
                    HttpMethod.GET, client.target("target"), null, "payload", Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest handlePostRequest exception
     */
    @Test
    public void testHandleRestRequestHandlePostRequestException() {
        System.out.println("testHandleRestRequestHandlePostRequestException");
        restClientMockUpHelper.initializeHandleRestRequestHandleExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                    new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class,
                        Class.class},
                    HttpMethod.POST, client.target("target"), null, "payload", Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest handlePutRequest exception
     */
    @Test
    public void testHandleRestRequestHandlePutRequestException() {
        System.out.println("testHandleRestRequestHandlePutRequestException");
        restClientMockUpHelper.initializeHandleRestRequestHandleExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                    new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class,
                        Class.class},
                    HttpMethod.PUT, client.target("target"), null, "payload", Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest handleDeleteRequest exception
     */
    @Test
    public void testHandleRestRequestHandleDeleteRequestException() {
        System.out.println("testHandleRestRequestHandleDeleteRequestException");
        restClientMockUpHelper.initializeHandleRestRequestHandleExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                    new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class,
                        Class.class},
                    HttpMethod.DELETE, client.target("target"), null, "payload", Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest handleGetRequest null
     */
    @Test
    public void testHandleRestRequestHandleGetRequestNull() {
        System.out.println("testHandleRestRequestHandleGetRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestHandleNullMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.GET, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected to find null result", null, result);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest handlePostRequest null
     */
    @Test
    public void testHandleRestRequestHandlePostRequestNull() {
        System.out.println("testHandleRestRequestHandlePostRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestHandleNullMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.POST, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected to find null result", null, result);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest handlePutRequest null
     */
    @Test
    public void testHandleRestRequestHandlePutRequestNull() {
        System.out.println("testHandleRestRequestHandlePutRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestHandleNullMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.PUT, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected to find null result", null, result);
    }

    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService. test
     * handleRestRequest handleDeleteRequest null
     */
    @Test
    public void testHandleRestRequestHandleDeleteRequestNull() {
        System.out.println("testHandleRestRequestHandleDeleteRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestHandleNullMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[]{String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.DELETE, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected to find null result", null, result);
    }

    /**
     * Test of buildGetRequest method, of class OceanSchedulesRestExchangeService. test
     * buildGetRequest null webTarget
     */
    @Test
    public void testBuildGetRequestNullWebTarget() {
        System.out.println("testBuildGetRequestNullWebTarget");
        restClientMockUpHelper.initializeBuildHttpRequestSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "buildGetRequest",
                    WebTarget.class, Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of buildGetRequest method, of class OceanSchedulesRestExchangeService. test
     * buildPostRequest null webTarget
     */
    @Test
    public void testBuildPostRequestNullWebTarget() {
        System.out.println("testBuildPostRequestNullWebTarget");
        restClientMockUpHelper.initializeBuildHttpRequestSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "buildPostRequest",
                    WebTarget.class, Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of buildGetRequest method, of class OceanSchedulesRestExchangeService. test
     * buildPutRequest null webTarget
     */
    @Test
    public void testBuildPutRequestNullWebTarget() {
        System.out.println("testBuildPutRequestNullWebTarget");
        restClientMockUpHelper.initializeBuildHttpRequestSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "buildPutRequest",
                    WebTarget.class, Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of buildGetRequest method, of class OceanSchedulesRestExchangeService. test
     * buildDeleteRequest null webTarget
     */
    @Test
    public void testBuildDeleteRequestNullWebTarget() {
        System.out.println("testBuildDeleteRequestNullWebTarget");
        restClientMockUpHelper.initializeBuildHttpRequestSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "buildDeleteRequest",
                    WebTarget.class, Map.class);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of buildGetRequest method, of class OceanSchedulesRestExchangeService. test
     * buildGetRequest success
     */
    @Test
    public void testBuildGetRequestSuccess() {
        System.out.println("testBuildGetRequestSuccess");
        restClientMockUpHelper.initializeBuildHttpRequestSuccessMockUp();
        Invocation.Builder result = Deencapsulation.invoke(restExchangeService, "buildGetRequest",
                new Class<?>[]{WebTarget.class, Map.class}, client.target("target"), null);
        Assert.assertNotEquals("Expected to find non null result", null, result);
    }

    /**
     * Test of buildGetRequest method, of class OceanSchedulesRestExchangeService. test
     * buildPostRequest success
     */
    @Test
    public void testBuildPostRequestSuccess() {
        System.out.println("testBuildPostRequestSuccess");
        restClientMockUpHelper.initializeBuildHttpRequestSuccessMockUp();
        Invocation.Builder result = Deencapsulation.invoke(restExchangeService, "buildPostRequest",
                new Class<?>[]{WebTarget.class, Map.class}, client.target("target"), null);
        Assert.assertNotEquals("Expected to find non null result", null, result);
    }

    /**
     * Test of builGetRequest method, of class OceanSchedulesRestExchangeService. test
     * buildPutRequest success
     */
    @Test
    public void testBuildPutRequestSuccess() {
        System.out.println("testBuildPutRequestSuccess");
        restClientMockUpHelper.initializeBuildHttpRequestSuccessMockUp();
        Invocation.Builder result = Deencapsulation.invoke(restExchangeService, "buildPutRequest",
                new Class<?>[]{WebTarget.class, Map.class}, client.target("target"), null);
        Assert.assertNotEquals("Expected to find non null result", null, result);
    }

    /**
     * Test of buildGetRequest method, of class OceanSchedulesRestExchangeService. test
     * buildDeleteRequest success
     */
    @Test
    public void testBuildDeleteRequestSuccess() {
        System.out.println("testBuildDeleteRequestSuccess");
        restClientMockUpHelper.initializeBuildHttpRequestSuccessMockUp();
        Invocation.Builder result = Deencapsulation.
                invoke(restExchangeService, "buildDeleteRequest", new Class<?>[]{WebTarget.class,
            Map.class}, client.target("target"), (Object) null);
        Assert.assertNotEquals("Expected to find non null result", null, result);
    }

    private ServiceDiscoveryConfig buildServiceDiscoveryConfig() {
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setProtocol("http");
        serviceDiscoveryConfig.setDomain("www.inttra-api.na");
        serviceDiscoveryConfig.setPort("9990");
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setPath("/schedule");
        serviceDiscoveryConfig.setMethod(HttpMethod.GET);
        serviceDiscoveryConfig.setOwner("scac1001");
        serviceDiscoveryConfig.setType("schedule");
        serviceDiscoveryConfig.setQueryParams(new HashMap<>());
        return serviceDiscoveryConfig;
    }

}
