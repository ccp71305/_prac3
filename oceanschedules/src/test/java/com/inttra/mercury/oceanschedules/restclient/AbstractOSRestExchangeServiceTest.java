package com.inttra.mercury.oceanschedules.restclient;

import com.inttra.mercury.model.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.ScheduleRTO;
import com.inttra.mercury.oceanschedules.service.ScheduleService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.ws.rs.HttpMethod;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.ClientBuilder;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.Response;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Unit tests for the AbstractOSRestExchangeService class
 * 
 */
@RunWith(JMockit.class)
public class AbstractOSRestExchangeServiceTest {
    
    private final Client client = ClientBuilder.newClient();
    
    private final ScheduleService abstractOSRestExchangeService;
    
    private final AbstractOSRestExchangeServiceMockUp restClientMockUpHelper;
    
    public AbstractOSRestExchangeServiceTest() {
        restClientMockUpHelper = new AbstractOSRestExchangeServiceMockUp(client);
        abstractOSRestExchangeService = new ScheduleService(client, restClientMockUpHelper.getConfig());
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
        
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * test doPerformRestRequest null serviceDiscoveryConfig
     */
    @Test
    public void testDoPerformRestRequestNullSvcDisc() {
        System.out.println("testDoPerformRestRequestNullSvcDisc");
        restClientMockUpHelper.initializeDoPerformRestRequestNullWebTargetMockUp();
        int errorCode = 999999999;
        try {
            abstractOSRestExchangeService.doPerformRestRequest(null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * test doPerformRestRequest success null webTarget
     */
    @Test
    public void testDoPerformRestRequestSuccessNullWebTarget() {
        System.out.println("testDoPerformRestRequestSuccessNullWebTarget");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        restClientMockUpHelper.initializeDoPerformRestRequestNullWebTargetMockUp();
        int errorCode = 999999999;
        try {
            abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * test doPerformRestRequest null serviceDiscoveryConfig with buildBaseUrl returns object
     */
    @Test
    public void testDoPerformRestRequestNullSvcDiscBaseUrlNull() {
        System.out.println("testDoPerformRestRequestNullSvcDisc");
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            abstractOSRestExchangeService.doPerformRestRequest(null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * test doPerformRestRequest null serviceDiscoveryConfig and null payload
     */
    @Test
    public void testDoPerformRestRequestNullSvcDiscNullPayload() {
        System.out.println("testDoPerformRestRequestNullSvcDiscNullPayload");
        restClientMockUpHelper.initializeDoPerformRestRequestNullWebTargetMockUp();
        int errorCode = 999999999;
        try {
            abstractOSRestExchangeService.doPerformRestRequest(null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * test doPerformRestRequest null serviceDiscoveryConfig and null payload and null responseClass
     */
    @Test
    public void testDoPerformRestRequestNullSvcDiscNullPayloadNullResp() {
        System.out.println("testDoPerformRestRequestNullSvcDiscNullPayloadNullResp");
        restClientMockUpHelper.initializeDoPerformRestRequestNullWebTargetMockUp();
        int errorCode = 999999999;
        try {
            abstractOSRestExchangeService.doPerformRestRequest(null, null, null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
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
            abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, "payload", null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * null response class POST request
     */
    @Test
    public void testDoPerformRestRequestNullResponseClassPOST() {
        System.out.println("testDoPerformRestRequestNullResponseClassPOST");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.POST);
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, "payload", null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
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
            abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, "payload", null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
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
            abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, "payload", null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * null handleRestRequest
     */
    @Test
    public void testDoPerformRestRequestSuccessNullHandle() {
        System.out.println("testDoPerformRestRequestSuccessNullHandle");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.DELETE);
        restClientMockUpHelper.initializeDoPerformRestRequestNullHandleMockUp();
        List<Map> result = abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, "payload", Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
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
            abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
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
            abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * null responseClass POST request
     */
    @Test
    public void testDoPerformRestRequestNullPayloadPOST() {
        System.out.println("testDoPerformRestRequestNullResponseClassPOST");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.POST);
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> result = abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, null, Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * null responseClass PUT request
     */
    @Test
    public void testDoPerformRestRequestNullPayloadPUT() {
        System.out.println("testDoPerformRestRequestNullPayloadPUT");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.PUT);
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> result = abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, null, Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * success get
     */
    @Test
    public void testDoPerformRestRequestSuccessGET() {
        System.out.println("testDoPerformRestRequestSuccessGET");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.GET);
        ScheduleRTO scheduleRTO = new ScheduleRTO();
        scheduleRTO.setScac("scac1001");
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> response = abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, null, Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", response.get(0).get("scac"));
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * success post
     */
    @Test
    public void testDoPerformRestRequestSuccessPOST() {
        System.out.println("testDoPerformRestRequestSuccessPOST");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.POST);
        ScheduleRTO scheduleRTO = new ScheduleRTO();
        scheduleRTO.setScac("scac1001");
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> response = abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, "payload", Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", response.get(0).get("scac"));
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * success put
     */
    @Test
    public void testDoPerformRestRequestSuccessPUT() {
        System.out.println("testDoPerformRestRequestSuccessPUT");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.PUT);
        ScheduleRTO scheduleRTO = new ScheduleRTO();
        scheduleRTO.setScac("scac1001");
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> response = abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, "payload", Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", response.get(0).get("scac"));
    }
    
    /**
     * Test of doPerformRestRequest method, of class AbstractOSRestExchangeService.
     * success delete
     */
    @Test
    public void testDoPerformRestRequestSuccessDELETE() {
        System.out.println("testDoPerformRestRequestSuccessDELETE");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setMethod(HttpMethod.GET);
        ScheduleRTO scheduleRTO = new ScheduleRTO();
        scheduleRTO.setScac("scac1001");
        restClientMockUpHelper.initializeDoPerformRestRequestSuccessMockup();
        List<Map> response = abstractOSRestExchangeService.doPerformRestRequest(serviceDiscoveryConfig, null, Map.class);
        Assert.assertEquals("Expected response containing \"scac1001\" ", "scac1001", response.get(0).get("scac"));
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget null serviceDiscoveryConfig
     */
    @Test
    public void testbuildWebTargetNullServiceDiscoveryConfig() {
        System.out.println("testbuildWebTargetNullServiceDiscoveryConfig");
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", ServiceDiscoveryConfig.class);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget Success
     */
    @Test
    public void testbuildWebTargetRequiredSuccess() {
        System.out.println("testbuildWebTargetRequiredSuccess");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        serviceDiscoveryConfig.setPath(null);
        serviceDiscoveryConfig.setScac(null);
        serviceDiscoveryConfig.setMethod(null);
        serviceDiscoveryConfig.setType(null);
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected formed url ", "http://www.inttra-api.na:9990/mercury/oceanschedules/api", webTarget.getUri().toString());
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget protocol only
     */
    @Test
    public void testbuildWebTargetProtocolOnly() {
        System.out.println("testbuildWebTargetProtocolOnly");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setProtocol("http");
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget domain only
     */
    @Test
    public void testbuildWebTargetDomainOnly() {
        System.out.println("testbuildWebTargetDomainOnly");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setDomain("www.inttra-api.na");
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget port only
     */
    @Test
    public void testbuildWebTargetPortOnly() {
        System.out.println("testbuildWebTargetPortOnly");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setPort("9990");
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget baseUri only
     */
    @Test
    public void testbuildWebTargetBaseUriOnly() {
        System.out.println("testbuildWebTargetBaseUriOnly");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget all values Success
     */
    @Test
    public void testbuildWebTargetAllValuesSuccess() {
        System.out.println("testbuildBaseUrlAllValuesSuccess");
        ServiceDiscoveryConfig serviceDiscoveryConfig = buildServiceDiscoveryConfig();
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected formed url ", "http://www.inttra-api.na:9990/mercury/oceanschedules/api/schedule", webTarget.getUri().toASCIIString());
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget baseUri plus domain
     */
    @Test
    public void testbuildWebTargetBaseUriPlusDomain() {
        System.out.println("testbuildWebTargetBaseUriPlusDomain");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setDomain("www.inttra-api.na");
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget baseUri plus port
     */
    @Test
    public void testbuildWebTargetBaseUriPlusPort() {
        System.out.println("testbuildWebTargetBaseUriPlusPort");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setPort("9990");
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget baseUri plus path
     */
    @Test
    public void testbuildWebTargetBaseUriPlusPath() {
        System.out.println("testbuildWebTargetBaseUriPlusPath");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setPath("/schedule");
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget baseUri plus method
     */
    @Test
    public void testbuildWebTargetBaseUriPlusMethod() {
        System.out.println("testbuildWebTargetBaseUriPlusMethod");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setMethod(HttpMethod.GET);
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget baseUri plus scac
     */
    @Test
    public void testbuildWebTargetBaseUriPlusScac() {
        System.out.println("testbuildWebTargetBaseUriPlusScac");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setScac("scac1001");
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of buildWebTarget method, of class AbstractOSRestExchangeService.
     * test buildWebTarget baseUri plus type
     */
    @Test
    public void testbuildWebTargetBaseUriPlusType() {
        System.out.println("testbuildWebTargetBaseUriPlusType");
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        serviceDiscoveryConfig.setBaseUri("/mercury/oceanschedules/api");
        serviceDiscoveryConfig.setType("edi_schedule_data");
        WebTarget webTarget = Deencapsulation.invoke(abstractOSRestExchangeService, "buildWebTarget", serviceDiscoveryConfig);
        Assert.assertEquals("Expected null value returned ", null, webTarget);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest null values
     */
    @Test
    public void testHandleRestRequestNull() {
        System.out.println("testHandleRestRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", String.class, WebTarget.class, String.class, Class.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest null http method
     */
    @Test
    public void testHandleRestRequestNullHttpMethod() {
        System.out.println("testHandleRestRequestNullHttpMethod");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest",
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                null, client.target("uri"), "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest null webTarget
     */
    @Test
    public void testHandleRestRequestNullWebTarget() {
        System.out.println("testHandleRestRequestNullWebTarget");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest",
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                HttpMethod.GET, null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest null responseClass
     */
    @Test
    public void testHandleRestRequestNullResponseClass() {
        System.out.println("testHandleRestRequestNullResponseClass");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest",
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                HttpMethod.GET, client.target("target"), "payload", null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest null http method plus null target
     */
    @Test
    public void testHandleRestRequestNullHttpMethodPlusNullTarget() {
        System.out.println("testHandleRestRequestNullHttpMethodPlusNullTarget");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest",
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                null, null, "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest null http method plus null responseClass
     */
    @Test
    public void testHandleRestRequestNullHttpMethodPlusNullResponseClass() {
        System.out.println("testHandleRestRequestNullHttpMethodPlusNullResponseClass");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest",
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                null, client.target("target"), "payload", null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest null target plus null responseClass
     */
    @Test
    public void testHandleRestRequestNullTargetPlusNullResponseClass() {
        System.out.println("testHandleRestRequestNullTargetPlusNullResponseClass");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest",
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                HttpMethod.GET, null, "payload", null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest success all GET
     */
    @Test
    public void testHandleRestRequestSuccessAllGET() {
        System.out.println("testHandleRestRequestSuccessAllGET");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List<Map> result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class}, 
                HttpMethod.GET, client.target("target"), "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest success all POST
     */
    @Test
    public void testHandleRestRequestSuccessAllPOST() {
        System.out.println("testHandleRestRequestSuccessAllPOST");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List<Map> result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class}, 
                HttpMethod.POST, client.target("target"), "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest success all PUT
     */
    @Test
    public void testHandleRestRequestSuccessAllPUT() {
        System.out.println("testHandleRestRequestSuccessAllPUT");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List<Map> result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class}, 
                HttpMethod.PUT, client.target("target"), "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest success all DELETE
     */
    @Test
    public void testHandleRestRequestSuccessAllDELETE() {
        System.out.println("testHandleRestRequestSuccessAllDELETE");
        restClientMockUpHelper.initializeHandleRestRequestSuccessMockup();
        List<Map> result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class}, 
                HttpMethod.DELETE, client.target("target"), "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest handleGetRequest exception
     */
    @Test
    public void testHandleRestRequestHandleGetRequestException() {
        System.out.println("testHandleRestRequestHandleGetRequestException");
        restClientMockUpHelper.initializeHandleRestRequestHandleExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class}, 
                    HttpMethod.GET, client.target("target"), "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest handlePostRequest exception
     */
    @Test
    public void testHandleRestRequestHandlePostRequestException() {
        System.out.println("testHandleRestRequestHandlePostRequestException");
        restClientMockUpHelper.initializeHandleRestRequestHandleExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class}, 
                    HttpMethod.POST, client.target("target"), "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest handlePutRequest exception
     */
    @Test
    public void testHandleRestRequestHandlePutRequestException() {
        System.out.println("testHandleRestRequestHandlePutRequestException");
        restClientMockUpHelper.initializeHandleRestRequestHandleExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class}, 
                    HttpMethod.PUT, client.target("target"), "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest handleDeleteRequest exception
     */
    @Test
    public void testHandleRestRequestHandleDeleteRequestException() {
        System.out.println("testHandleRestRequestHandleDeleteRequestException");
        restClientMockUpHelper.initializeHandleRestRequestHandleExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class}, 
                    HttpMethod.DELETE, client.target("target"), "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_REQUEST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest resolveGetResponse null
     */
    @Test
    public void testHandleRestRequestResolveGetResponseNull() {
        System.out.println("testHandleRestRequestResolveGetResponseNull");
        restClientMockUpHelper.initializeHandleRestRequestResolveNullMockup();
        List<Map> result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                HttpMethod.GET, client.target("target"), "payload", Map.class);
        Assert.assertEquals("Expected null response body data ", null, result);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest resolvePostResponse null
     */
    @Test
    public void testHandleRestRequestResolvePostResponseNull() {
        System.out.println("testHandleRestRequestResolvePostResponseNull");
        restClientMockUpHelper.initializeHandleRestRequestResolveNullMockup();
        List<Map> result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                HttpMethod.POST, client.target("target"), "payload", Map.class);
        Assert.assertEquals("Expected null response body data ", null, result);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest resolvePutResponse null
     */
    @Test
    public void testHandleRestRequestResolvePutResponseNull() {
        System.out.println("testHandleRestRequestResolvePutResponseNull");
        restClientMockUpHelper.initializeHandleRestRequestResolveNullMockup();
        List<Map> result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                HttpMethod.PUT, client.target("target"), "payload", Map.class);
        Assert.assertEquals("Expected null response body data ", null, result);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest resolveDeleteResponse null
     */
    @Test
    public void testHandleRestRequestResolveDeleteResponseNull() {
        System.out.println("testHandleRestRequestResolveDeleteResponseNull");
        restClientMockUpHelper.initializeHandleRestRequestResolveNullMockup();
        List<Map> result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                HttpMethod.DELETE, client.target("target"), "payload", Map.class);
        Assert.assertEquals("Expected null response body data ", null, result);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest handleGetRequest exception
     */
    @Test
    public void testHandleRestRequestHandleGetRequestNull() {
        System.out.println("testHandleRestRequestHandleGetRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestHandleNullMockup();
        List<Map> result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                HttpMethod.GET, client.target("target"), "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest handlePostRequest exception
     */
    @Test
    public void testHandleRestRequestHandlePostRequestNull() {
        System.out.println("testHandleRestRequestHandlePostRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestHandleNullMockup();
        List<Map> result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                HttpMethod.POST, client.target("target"), "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest handlePutRequest exception
     */
    @Test
    public void testHandleRestRequestHandlePutRequestNull() {
        System.out.println("testHandleRestRequestHandlePutRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestHandleNullMockup();
        List<Map> result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                HttpMethod.PUT, client.target("target"), "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest handleDeleteRequest exception
     */
    @Test
    public void testHandleRestRequestHandleDeleteRequestNull() {
        System.out.println("testHandleRestRequestHandleDeleteRequestNull");
        restClientMockUpHelper.initializeHandleRestRequestHandleNullMockup();
        List<Map> result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class},
                HttpMethod.DELETE, client.target("target"), "payload", Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest resolveGetResponse exception
     */
    @Test
    public void testHandleRestRequestResolveGetResponseException() {
        System.out.println("testHandleRestRequestResolveGetResponseException");
        restClientMockUpHelper.initializeHandleRestRequestResolveExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class}, 
                    HttpMethod.GET, client.target("target"), "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest resolvePostResponse exception
     */
    @Test
    public void testHandleRestRequestResolvePostResponseException() {
        System.out.println("testHandleRestRequestResolvePostResponseException");
        restClientMockUpHelper.initializeHandleRestRequestResolveExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class}, 
                    HttpMethod.POST, client.target("target"), "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest resolvePutResponse exception
     */
    @Test
    public void testHandleRestRequestResolvePutResponseException() {
        System.out.println("testHandleRestRequestResolvePutresponseException");
        restClientMockUpHelper.initializeHandleRestRequestResolveExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class}, 
                    HttpMethod.PUT, client.target("target"), "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleRestRequest method, of class AbstractOSRestExchangeService.
     * test handleRestRequest resolveDeleteResponse exception
     */
    @Test
    public void testHandleRestRequestResolveDeleteResponseException() {
        System.out.println("testHandleRestRequestResolveDeleteResponseException");
        restClientMockUpHelper.initializeHandleRestRequestResolveExceptionMockup();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleRestRequest", 
                    new Class<?>[] {String.class, WebTarget.class, Object.class, Class.class}, 
                    HttpMethod.DELETE, client.target("target"), "payload", Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class AbstractOSRestExchangeService.
     * test handleGetRequest null webTarget
     */
    @Test
    public void testHandleGetRequestNullWebTarget() {
        System.out.println("testHandleGetRequestNullWebTarget");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleGetRequest", 
                    WebTarget.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class AbstractOSRestExchangeService.
     * test handlePostRequest null webTarget
     */
    @Test
    public void testHandlePostRequestNullWebTarget() {
        System.out.println("testHandlePostRequestNullWebTarget");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handlePostRequest", 
                    WebTarget.class, "payload");
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class AbstractOSRestExchangeService.
     * test handlePutRequest null webTarget
     */
    @Test
    public void testHandlePutRequestNullWebTarget() {
        System.out.println("testHandlePutRequestNullWebTarget");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handlePutRequest", 
                    WebTarget.class, "payload");
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class AbstractOSRestExchangeService.
     * test handleDeleteRequest null webTarget
     */
    @Test
    public void testHandleDeleteRequestNullWebTarget() {
        System.out.println("testHandleDeleteRequestNullWebTarget");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleDeleteRequest", 
                    WebTarget.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class AbstractOSRestExchangeService.
     * test handleGetRequest success
     */
    @Test
    public void testHandleGetRequestSuccess() {
        System.out.println("testHandleGetRequestSuccess");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        Response result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleGetRequest", client.target("target"));
        Assert.assertEquals("Expected to find result response status OK", Response.Status.OK.getStatusCode(), result.getStatus());
    }
    
    /**
     * Test of handleGetRequest method, of class AbstractOSRestExchangeService.
     * test handlePostRequest success
     */
    @Test
    public void testHandlePostRequestSuccess() {
        System.out.println("testHandlePostRequestSuccess");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        Response result = Deencapsulation.invoke(abstractOSRestExchangeService, "handlePostRequest", client.target("target"), "payload");
        Assert.assertEquals("Expected to find result response status CREATED", Response.Status.CREATED.getStatusCode(), result.getStatus());
    }
    
    /**
     * Test of handleGetRequest method, of class AbstractOSRestExchangeService.
     * test handlePutRequest success
     */
    @Test
    public void testHandlePutRequestSuccess() {
        System.out.println("testHandlePutRequestSuccess");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        Response result = Deencapsulation.invoke(abstractOSRestExchangeService, "handlePutRequest", client.target("target"), "payload");
        Assert.assertEquals("Expected to find result response status OK", Response.Status.OK.getStatusCode(), result.getStatus());
    }
    
    /**
     * Test of handleGetRequest method, of class AbstractOSRestExchangeService.
     * test handleDeleteRequest success
     */
    @Test
    public void testHandleDeleteRequestSuccess() {
        System.out.println("testHandleDeleteRequestSuccess");
        restClientMockUpHelper.initializeHandleHttpRequestSuccessMockUp();
        Response result = Deencapsulation.invoke(abstractOSRestExchangeService, "handleDeleteRequest", client.target("target"));
        Assert.assertEquals("Expected to find result response status OK", Response.Status.ACCEPTED.getStatusCode(), result.getStatus());
    }
    
    /**
     * Test of handleGetRequest method, of class AbstractOSRestExchangeService.
     * test handleGetRequest perform exception
     */
    @Test
    public void testHandleGetRequestPerformException() {
        System.out.println("testHandleGetRequestPerformException");
        restClientMockUpHelper.initializeHandleHttpRequestPerformExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleGetRequest", 
                    client.target("target"));
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class AbstractOSRestExchangeService.
     * test handlePostRequest perform exception
     */
    @Test
    public void testHandlePostRequestPerformException() {
        System.out.println("testHandlePostRequestPerformException");
        restClientMockUpHelper.initializeHandleHttpRequestPerformExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handlePostRequest", 
                    client.target("target"), "payload");
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class AbstractOSRestExchangeService.
     * test handlePutRequest perform exception
     */
    @Test
    public void testHandlePutRequestPerformException() {
        System.out.println("testHandlePutRequestPerformException");
        restClientMockUpHelper.initializeHandleHttpRequestPerformExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handlePutRequest", 
                    client.target("target"), "payload");
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected errorCode ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of handleGetRequest method, of class AbstractOSRestExchangeService.
     * test handleDeleteRequest perform exception
     */
    @Test
    public void testHandleDeleteRequestPerformException() {
        System.out.println("testHandleDeleteRequestPerformException");
        restClientMockUpHelper.initializeHandleHttpRequestPerformExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(abstractOSRestExchangeService, "handleDeleteRequest", 
                    client.target("target"));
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
        serviceDiscoveryConfig.setScac("scac1001");
        serviceDiscoveryConfig.setType("schedule");
        serviceDiscoveryConfig.setQueryParams(new HashMap<>());
        return serviceDiscoveryConfig;
    }

}
