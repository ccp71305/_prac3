package com.inttra.mercury.oceanschedules.restclient;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.AuthorizationService;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.HttpMethod;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Response;
import mockit.Deencapsulation;
import mockit.Mocked;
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
    
    @Mocked
    private final AuthorizationService authorizationService;
    
    @Mocked
    private ServiceLocator serviceLocator;
    
    private final OceanSchedulesRestExchangeServiceMockUp restClientMockUpHelper;
    
    public OceanSchedulesRestExchangeServiceTest() {
        client = ClientBuilder.newClient();
        authorizationService = new AuthorizationService(serviceLocator);
        restExchangeService = new OceanSchedulesRestExchangeService(client, authorizationService);
        restClientMockUpHelper = new OceanSchedulesRestExchangeServiceMockUp(client);
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * test doPerformRestRequest null serviceDiscoveryConfig
     */
    @Test
    public void testDoPerformRestRequestNullSvcDisc() {
        System.out.println("testDoPerformRestRequestNullSvcDisc");
        restClientMockUpHelper.initializeDoPerformRestRequestNullWebTargetMockUp();
        int errorCode = 999999999;
        try {
            restExchangeService.exchange(null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * test doPerformRestRequest success null webTarget
     */
    @Test
    public void testDoPerformRestRequestSuccessNullWebTarget() {
        System.out.println("testDoPerformRestRequestSuccessNullWebTarget");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        restClientMockUpHelper.initializeDoPerformRestRequestNullWebTargetMockUp();
        int errorCode = 999999999;
        try {
            restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_WEBTARGET_BUILD_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * test doPerformRestRequest null serviceDiscoveryConfig with buildBaseUrl returns object
     */
    @Test
    public void testDoPerformRestRequestNullSvcDiscBaseUrlNull() {
        System.out.println("testDoPerformRestRequestNullSvcDisc");
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            restExchangeService.exchange(null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * null response class GET request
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
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * null response class POST request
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
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * null response class PUT request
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
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * null response class DELETE request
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
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * null handleRestRequest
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
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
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
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * null responseClass POST request
     */
    @Test
    public void testDoPerformRestRequestNullPayloadPOST() {
        System.out.println("testDoPerformRestRequestNullResponseClassPOST");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.POST);
        serviceDiscoveryConfig.setPayload(null);
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> result = restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * null responseClass PUT request
     */
    @Test
    public void testDoPerformRestRequestNullPayloadPUT() {
        System.out.println("testDoPerformRestRequestNullPayloadPUT");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.PUT);
        serviceDiscoveryConfig.setPayload(null);
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> result = restExchangeService.exchange(serviceDiscoveryConfig, Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * success get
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
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", response.get(0).get("scac"));
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * success post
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
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", response.get(0).get("scac"));
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * success put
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
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", response.get(0).get("scac"));
    }
    
    /**
     * Test of doPerformRestRequest method, of class OceanSchedulesRestExchangeService.
     * success delete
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
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", response.get(0).get("scac"));
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget null serviceDiscoveryConfig
     */
    @Test
    public void testbuildWebTargetNullServiceDiscoveryConfig() {
        System.out.println("testbuildWebTargetNullServiceDiscoveryConfig");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", ServiceDiscoveryConfig.class);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget Success
     */
    @Test
    public void testbuildWebTargetRequiredSuccess() {
        System.out.println("testbuildWebTargetRequiredSuccess");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setPath(null);
        serviceDiscoveryConfig.setOwner(null);
        serviceDiscoveryConfig.setMethod(null);
        serviceDiscoveryConfig.setType(null);
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected formed url ", "http://www.inttra-api.na:9990/mercury/oceanschedules/api", webTarget.getUri().toString());
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget protocol only
     */
    @Test
    public void testbuildWebTargetProtocolOnly() {
        System.out.println("testbuildWebTargetProtocolOnly");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setProtocol("http");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget domain only
     */
    @Test
    public void testbuildWebTargetDomainOnly() {
        System.out.println("testbuildWebTargetDomainOnly");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setDomain("www.inttra-api.na");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget port only
     */
    @Test
    public void testbuildWebTargetPortOnly() {
        System.out.println("testbuildWebTargetPortOnly");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setPort("9990");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget baseUri only
     */
    @Test
    public void testbuildWebTargetBaseUriOnly() {
        System.out.println("testbuildWebTargetBaseUriOnly");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget all values Success
     */
    @Test
    public void testbuildWebTargetAllValuesSuccess() {
        System.out.println("testbuildBaseUrlAllValuesSuccess");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected formed url ", "http://www.inttra-api.na:9990/mercury/oceanschedules/api/schedule", webTarget.getUri().toASCIIString());
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget baseUri plus domain
     */
    @Test
    public void testbuildWebTargetBaseUriPlusDomain() {
        System.out.println("testbuildWebTargetBaseUriPlusDomain");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setDomain("www.inttra-api.na");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget baseUri plus port
     */
    @Test
    public void testbuildWebTargetBaseUriPlusPort() {
        System.out.println("testbuildWebTargetBaseUriPlusPort");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setPort("9990");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget baseUri plus path
     */
    @Test
    public void testbuildWebTargetBaseUriPlusPath() {
        System.out.println("testbuildWebTargetBaseUriPlusPath");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setPath("/schedule");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget baseUri plus method
     */
    @Test
    public void testbuildWebTargetBaseUriPlusMethod() {
        System.out.println("testbuildWebTargetBaseUriPlusMethod");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setMethod(HttpMethod.GET);
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget baseUri plus scac
     */
    @Test
    public void testbuildWebTargetBaseUriPlusScac() {
        System.out.println("testbuildWebTargetBaseUriPlusScac");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setOwner("scac1001");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class OceanSchedulesRestExchangeService.
     * test buildWebTarget baseUri plus type
     */
    @Test
    public void testbuildWebTargetBaseUriPlusType() {
        System.out.println("testbuildWebTargetBaseUriPlusType");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setType("schedule");
        WebTarget webTarget = Deencapsulation.invoke(restExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest null values
     */
    @Test
    public void testHandleRestRequestNull() {
        System.out.println("testHandleRestRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest", String.class, WebTarget.class, Map.class, String.class, Class.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest null http method
     */
    @Test
    public void testHandleRestRequestNullHttpMethod() {
        System.out.println("testHandleRestRequestNullHttpMethod");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                null, client.target("uri"), null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest null webTarget
     */
    @Test
    public void testHandleRestRequestNullWebTarget() {
        System.out.println("testHandleRestRequestNullWebTarget");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.GET, null, null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest null responseClass
     */
    @Test
    public void testHandleRestRequestNullResponseClass() {
        System.out.println("testHandleRestRequestNullResponseClass");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.GET, client.target("target"), null, "payload", null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest null http method plus null target
     */
    @Test
    public void testHandleRestRequestNullHttpMethodPlusNullTarget() {
        System.out.println("testHandleRestRequestNullHttpMethodPlusNullTarget");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                null, null, null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest null http method plus null responseClass
     */
    @Test
    public void testHandleRestRequestNullHttpMethodPlusNullResponseClass() {
        System.out.println("testHandleRestRequestNullHttpMethodPlusNullResponseClass");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                null, client.target("target"), null, "payload", null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest null target plus null responseClass
     */
    @Test
    public void testHandleRestRequestNullTargetPlusNullResponseClass() {
        System.out.println("testHandleRestRequestNullTargetPlusNullResponseClass");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest",
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.GET, null, null, "payload", null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest success all GET
     */
    @Test
    public void testHandleRestRequestSuccessAllGET() {
        System.out.println("testHandleRestRequestSuccessAllGET");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class}, 
                HttpMethod.GET, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest success all POST
     */
    @Test
    public void testHandleRestRequestSuccessAllPOST() {
        System.out.println("testHandleRestRequestSuccessAllPOST");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class}, 
                HttpMethod.POST, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest success all PUT
     */
    @Test
    public void testHandleRestRequestSuccessAllPUT() {
        System.out.println("testHandleRestRequestSuccessAllPUT");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class}, 
                HttpMethod.PUT, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest success all DELETE
     */
    @Test
    public void testHandleRestRequestSuccessAllDELETE() {
        System.out.println("testHandleRestRequestSuccessAllDELETE");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class}, 
                HttpMethod.DELETE, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest handleGetRequest exception
     */
    @Test
    public void testHandleRestRequestHandleGetRequestException() {
        System.out.println("testHandleRestRequestHandleGetRequestException");
        restClientMockUpHelper.initializeHandleRestRequestHandleExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class}, 
                    HttpMethod.GET, client.target("target"), null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest handlePostRequest exception
     */
    @Test
    public void testHandleRestRequestHandlePostRequestException() {
        System.out.println("testHandleRestRequestHandlePostRequestException");
        restClientMockUpHelper.initializeHandleRestRequestHandleExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class}, 
                    HttpMethod.POST, client.target("target"), null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest handlePutRequest exception
     */
    @Test
    public void testHandleRestRequestHandlePutRequestException() {
        System.out.println("testHandleRestRequestHandlePutRequestException");
        restClientMockUpHelper.initializeHandleRestRequestHandleExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class}, 
                    HttpMethod.PUT, client.target("target"), null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest handleDeleteRequest exception
     */
    @Test
    public void testHandleRestRequestHandleDeleteRequestException() {
        System.out.println("testHandleRestRequestHandleDeleteRequestException");
        restClientMockUpHelper.initializeHandleRestRequestHandleExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class}, 
                    HttpMethod.DELETE, client.target("target"), null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest resolveGetResponse null
     */
    @Test
    public void testHandleRestRequestResolveGetResponseNull() {
        System.out.println("testHandleRestRequestResolveGetResponseNull");
        restClientMockUpHelper.initializeHandleRestRequestResolveNullMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.GET, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected null response body data ", null, result);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest resolvePostResponse null
     */
    @Test
    public void testHandleRestRequestResolvePostResponseNull() {
        System.out.println("testHandleRestRequestResolvePostResponseNull");
        restClientMockUpHelper.initializeHandleRestRequestResolveNullMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.POST, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected null response body data ", null, result);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest resolvePutResponse null
     */
    @Test
    public void testHandleRestRequestResolvePutResponseNull() {
        System.out.println("testHandleRestRequestResolvePutResponseNull");
        restClientMockUpHelper.initializeHandleRestRequestResolveNullMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.PUT, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected null response body data ", null, result);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest resolveDeleteResponse null
     */
    @Test
    public void testHandleRestRequestResolveDeleteResponseNull() {
        System.out.println("testHandleRestRequestResolveDeleteResponseNull");
        restClientMockUpHelper.initializeHandleRestRequestResolveNullMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.DELETE, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected null response body data ", null, result);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest handleGetRequest exception
     */
    @Test
    public void testHandleRestRequestHandleGetRequestNull() {
        System.out.println("testHandleRestRequestHandleGetRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestHandleNullMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.GET, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest handlePostRequest exception
     */
    @Test
    public void testHandleRestRequestHandlePostRequestNull() {
        System.out.println("testHandleRestRequestHandlePostRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestHandleNullMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.POST, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest handlePutRequest exception
     */
    @Test
    public void testHandleRestRequestHandlePutRequestNull() {
        System.out.println("testHandleRestRequestHandlePutRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestHandleNullMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.PUT, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest handleDeleteRequest exception
     */
    @Test
    public void testHandleRestRequestHandleDeleteRequestNull() {
        System.out.println("testHandleRestRequestHandleDeleteRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestHandleNullMockup();
        List<Map> result = Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class},
                HttpMethod.DELETE, client.target("target"), null, "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest resolveGetResponse exception
     */
    @Test
    public void testHandleRestRequestResolveGetResponseException() {
        System.out.println("testHandleRestRequestResolveGetResponseException");
        restClientMockUpHelper.initializeHandleRestRequestResolveExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class}, 
                    HttpMethod.GET, client.target("target"), null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest resolvePostResponse exception
     */
    @Test
    public void testHandleRestRequestResolvePostResponseException() {
        System.out.println("testHandleRestRequestResolvePostResponseException");
        restClientMockUpHelper.initializeHandleRestRequestResolveExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class}, 
                    HttpMethod.POST, client.target("target"), null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest resolvePutResponse exception
     */
    @Test
    public void testHandleRestRequestResolvePutResponseException() {
        System.out.println("testHandleRestRequestResolvePutresponseException");
        restClientMockUpHelper.initializeHandleRestRequestResolveExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class}, 
                    HttpMethod.PUT, client.target("target"), null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class OceanSchedulesRestExchangeService.
     * test handleRestRequest resolveDeleteResponse exception
     */
    @Test
    public void testHandleRestRequestResolveDeleteResponseException() {
        System.out.println("testHandleRestRequestResolveDeleteResponseException");
        restClientMockUpHelper.initializeHandleRestRequestResolveExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Map.class, Object.class, Class.class}, 
                    HttpMethod.DELETE, client.target("target"), null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class OceanSchedulesRestExchangeService.
     * test handleGetRequest null webTarget
     */
    @Test
    public void testHandleGetRequestNullWebTarget() {
        System.out.println("testHandleGetRequestNullWebTarget");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleGetRequest", 
                    WebTarget.class, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class OceanSchedulesRestExchangeService.
     * test handlePostRequest null webTarget
     */
    @Test
    public void testHandlePostRequestNullWebTarget() {
        System.out.println("testHandlePostRequestNullWebTarget");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handlePostRequest", 
                    WebTarget.class, Map.class, "payload");
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class OceanSchedulesRestExchangeService.
     * test handlePutRequest null webTarget
     */
    @Test
    public void testHandlePutRequestNullWebTarget() {
        System.out.println("testHandlePutRequestNullWebTarget");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handlePutRequest", 
                    WebTarget.class, Map.class, "payload");
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class OceanSchedulesRestExchangeService.
     * test handleDeleteRequest null webTarget
     */
    @Test
    public void testHandleDeleteRequestNullWebTarget() {
        System.out.println("testHandleDeleteRequestNullWebTarget");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleDeleteRequest", 
                    WebTarget.class, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class OceanSchedulesRestExchangeService.
     * test handleGetRequest success
     */
    @Test
    public void testHandleGetRequestSuccess() {
        System.out.println("testHandleGetRequestSuccess");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        Response result = Deencapsulation.invoke(restExchangeService, "handleGetRequest", new Class<?>[] { WebTarget.class, Map.class }, client.target("target"), null);
        Assert.assertEquals("Expected to find result response status OK", Response.Status.OK.getStatusCode(), result.getStatus());
    }
    
    /**
     * Test of handleGetRequest method, of class OceanSchedulesRestExchangeService.
     * test handlePostRequest success
     */
    @Test
    public void testHandlePostRequestSuccess() {
        System.out.println("testHandlePostRequestSuccess");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        Response result = Deencapsulation.invoke(restExchangeService, "handlePostRequest", new Class<?>[] { WebTarget.class, Map.class, Object.class }, client.target("target"), null, "payload");
        Assert.assertEquals("Expected to find result response status CREATED", Response.Status.CREATED.getStatusCode(), result.getStatus());
    }
    
    /**
     * Test of handleGetRequest method, of class OceanSchedulesRestExchangeService.
     * test handlePutRequest success
     */
    @Test
    public void testHandlePutRequestSuccess() {
        System.out.println("testHandlePutRequestSuccess");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        Response result = Deencapsulation.invoke(restExchangeService, "handlePutRequest", new Class<?>[] { WebTarget.class, Map.class, Object.class }, client.target("target"), null, "payload");
        Assert.assertEquals("Expected to find result response status OK", Response.Status.OK.getStatusCode(), result.getStatus());
    }
    
    /**
     * Test of handleGetRequest method, of class OceanSchedulesRestExchangeService.
     * test handleDeleteRequest success
     */
    @Test
    public void testHandleDeleteRequestSuccess() {
        System.out.println("testHandleDeleteRequestSuccess");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        Response result = Deencapsulation.invoke(restExchangeService, "handleDeleteRequest", new Class<?>[] { WebTarget.class, Map.class }, client.target("target"), (Object) null);
        Assert.assertEquals("Expected to find result response status OK", Response.Status.ACCEPTED.getStatusCode(), result.getStatus());
    }
    
    /**
     * Test of handleGetRequest method, of class OceanSchedulesRestExchangeService.
     * test handleGetRequest perform exception
     */
    @Test
    public void testHandleGetRequestPerformException() {
        System.out.println("testHandleGetRequestPerformException");
        restClientMockUpHelper.initializeHandleHttpRequestPerformExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleGetRequest", new Class<?>[] { WebTarget.class, Map.class },
                    client.target("target"), null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class OceanSchedulesRestExchangeService.
     * test handlePostRequest perform exception
     */
    @Test
    public void testHandlePostRequestPerformException() {
        System.out.println("testHandlePostRequestPerformException");
        restClientMockUpHelper.initializeHandleHttpRequestPerformExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handlePostRequest", new Class<?>[] { WebTarget.class, Map.class, Object.class },
                    client.target("target"), null, "payload");
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class OceanSchedulesRestExchangeService.
     * test handlePutRequest perform exception
     */
    @Test
    public void testHandlePutRequestPerformException() {
        System.out.println("testHandlePutRequestPerformException");
        restClientMockUpHelper.initializeHandleHttpRequestPerformExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handlePutRequest", new Class<?>[] { WebTarget.class, Map.class, Object.class },
                    client.target("target"), null, "payload");
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class OceanSchedulesRestExchangeService.
     * test handleDeleteRequest perform exception
     */
    @Test
    public void testHandleDeleteRequestPerformException() {
        System.out.println("testHandleDeleteRequestPerformException");
        restClientMockUpHelper.initializeHandleHttpRequestPerformExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restExchangeService, "handleDeleteRequest", new Class<?>[] { WebTarget.class, Map.class },
                    client.target("target"), null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE.getErrorCode(), errorCode);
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
