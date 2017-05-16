package com.inttra.mercury.oceanschedules.restclient;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import java.util.List;
import java.util.Map;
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
 * Unit tests for the RestClientResponseResolver class
 * 
 */
@RunWith(JMockit.class)
public class RestClientResponseResolverTest {
    
    private final RestClientResponseResolver restClientResponseResolver;
    private final RestClientResponseResolverMockup restClientResponseResolverMockUp;
    
    public RestClientResponseResolverTest() {
        restClientResponseResolver = new RestClientResponseResolver();
        restClientResponseResolverMockUp = new RestClientResponseResolverMockup();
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
     * Test of resolveGetResponse method, of class RestClientResponseResolver.
     * null response
     */
    @Test
    public void testResolveGetResponseNullResponse() {
        System.out.println("testResolveGetResponseNullResponse");
        restClientResponseResolverMockUp.initializeResponseResolverSuccessMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolveGetResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolvePostResponse method, of class RestClientResponseResolver.
     * null response
     */
    @Test
    public void testResolvePostResponseNullResponse() {
        System.out.println("testResolvePostResponseNullResponse");
        restClientResponseResolverMockUp.initializeResponseResolverSuccessMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolvePostResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolvePutResponse method, of class RestClientResponseResolver.
     * null response
     */
    @Test
    public void testResolvePutResponseNullResponse() {
        System.out.println("testResolvePutResponseNullResponse");
        restClientResponseResolverMockUp.initializeResponseResolverSuccessMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolvePutResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolveDeleteResponse method, of class RestClientResponseResolver.
     * null response
     */
    @Test
    public void testResolveDeleteResponseNullResponse() {
        System.out.println("testResolveDeleteResponseNullResponse");
        restClientResponseResolverMockUp.initializeResponseResolverSuccessMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolveDeleteResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolveGetResponse method, of class RestClientResponseResolver.
     * null responseClass
     */
    @Test
    public void testResolveGetResponseNullResponseClass() {
        System.out.println("testResolveGetResponseNullResponseClass");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolveGetResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), null);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolvePostResponse method, of class RestClientResponseResolver.
     * null responseClass
     */
    @Test
    public void testResolvePostResponseNullResponseClass() {
        System.out.println("testResolvePostResponseNullResponseClass");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolvePostResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.CREATED).build(), null);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolvePutResponse method, of class RestClientResponseResolver.
     * null responseClass
     */
    @Test
    public void testResolvePutResponseNullResponseClass() {
        System.out.println("testResolvePutResponseNullResponseClass");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolvePutResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.ACCEPTED).build(), null);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolveDeleteResponse method, of class RestClientResponseResolver.
     * null responseClass
     */
    @Test
    public void testResolveDeleteResponseNullResponseClass() {
        System.out.println("testResolveDeleteResponseNullResponseClass");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolveDeleteResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), null);
        Assert.assertEquals("Expected null result ", null, result);
    }

    /**
     * Test of resolveGetResponse method, of class RestClientResponseResolver.
     * success
     */
    @Test
    public void testResolveGetResponseSuccess() {
        System.out.println("testResolveGetResponseSuccess");
        restClientResponseResolverMockUp.initializeResponseResolverSuccessMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolveGetResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of resolvePostResponse method, of class RestClientResponseResolver.
     * success
     */
    @Test
    public void testResolvePostResponseSuccessWithContent() {
        System.out.println("testResolvePostResponseSuccessWithContent");
        restClientResponseResolverMockUp.initializeResponseResolverSuccessMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolvePostResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.CREATED).build(), Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of resolvePostResponse method, of class RestClientResponseResolver.
     * success
     */
    @Test
    public void testResolvePostResponseSuccessNoContent() {
        System.out.println("testResolvePostResponseSuccessNoContent");
        restClientResponseResolverMockUp.initializeResponseResolverSuccessMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolvePostResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.NO_CONTENT).build(), Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolvePutResponse method, of class RestClientResponseResolver.
     * success
     */
    @Test
    public void testResolvePutResponseSuccess() {
        System.out.println("testResolvePutResponseSuccess");
        restClientResponseResolverMockUp.initializeResponseResolverSuccessMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolvePutResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of resolvePutResponse method, of class RestClientResponseResolver.
     * success
     */
    @Test
    public void testResolvePutResponseSuccessNoContent() {
        System.out.println("testResolvePutResponseSuccessNoContent");
        restClientResponseResolverMockUp.initializeResponseResolverSuccessMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolvePutResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.NO_CONTENT).build(), Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolveDeleteResponse method, of class RestClientResponseResolver.
     * success
     */
    @Test
    public void testResolveDeleteResponseSuccessOK() {
        System.out.println("testResolveDeleteResponseSuccess");
        restClientResponseResolverMockUp.initializeResponseResolverSuccessMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolveDeleteResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of resolveDeleteResponse method, of class RestClientResponseResolver.
     * success
     */
    @Test
    public void testResolveDeleteResponseSuccessAccepted() {
        System.out.println("testResolveDeleteResponseSuccessAccepted");
        restClientResponseResolverMockUp.initializeResponseResolverSuccessMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolveDeleteResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.ACCEPTED).build(), Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of resolveGetResponse method, of class RestClientResponseResolver.
     * null response null mapResponse
     */
    @Test
    public void testResolveGetResponseNullResponseNullMapResponse() {
        System.out.println("testResolveGetResponseNullResponseNullMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolveGetResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolvePostResponse method, of class RestClientResponseResolver.
     * null response null mapResponse
     */
    @Test
    public void testResolvePostResponseNullResponseNullMapResponse() {
        System.out.println("testResolvePostResponseNullResponseNullMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolvePostResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolvePutResponse method, of class RestClientResponseResolver.
     * null response null mapResponse
     */
    @Test
    public void testResolvePutResponseNullResponseNullMapResponse() {
        System.out.println("testResolvePutResponseNullResponseNullMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolvePutResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolveDeleteResponse method, of class RestClientResponseResolver.
     * null response null mapResponse
     */
    @Test
    public void testResolveDeleteResponseNullResponseNullMapResponse() {
        System.out.println("testResolveDeleteResponseNullResponseNullMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolveDeleteResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE.getErrorCode(), errorCode);
    }

    /**
     * Test of resolveGetResponse method, of class RestClientResponseResolver.
     * success null mapResponse
     */
    @Test
    public void testResolveGetResponseSuccessNullMapResponse() {
        System.out.println("testResolveGetResponseSuccessNullMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolveGetResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolvePostResponse method, of class RestClientResponseResolver.
     * success null mapResponse
     */
    @Test
    public void testResolvePostResponseSuccessWithContentNullMapResponse() {
        System.out.println("testResolvePostResponseSuccessWithContentNullMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolvePostResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.CREATED).build(), Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolvePostResponse method, of class RestClientResponseResolver.
     * success null mapResponse
     */
    @Test
    public void testResolvePostResponseSuccessNoContentNullResponse() {
        System.out.println("testResolvePostResponseSuccessNoContentNullResponse");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolvePostResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.NO_CONTENT).build(), Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolvePutResponse method, of class RestClientResponseResolver.
     * success null mapResponse
     */
    @Test
    public void testResolvePutResponseSuccessNullResponse() {
        System.out.println("testResolvePutResponseSuccessNullResponse");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolvePutResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolvePutResponse method, of class RestClientResponseResolver.
     * success null mapResponse
     */
    @Test
    public void testResolvePutResponseSuccessNoContentNullMapResponse() {
        System.out.println("testResolvePutResponseSuccessNoContentNullMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolvePutResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.NO_CONTENT).build(), Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolveDeleteResponse method, of class RestClientResponseResolver.
     * success null mapResponse
     */
    @Test
    public void testResolveDeleteResponseAcceptedNullMapResponse() {
        System.out.println("testResolveDeleteResponseAcceptedNullMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolveDeleteResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.ACCEPTED).build(), Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolveDeleteResponse method, of class RestClientResponseResolver.
     * success null mapResponse
     */
    @Test
    public void testResolveDeleteResponseOkNullMapResponse() {
        System.out.println("testResolveDeleteResponseOkNullMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverNullMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolveDeleteResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolveGetResponse method, of class RestClientResponseResolver.
     * null response exception mapResponse
     */
    @Test
    public void testResolveGetResponseNullResponseExceptionMapResponse() {
        System.out.println("testResolveGetResponseNullResponseExceptionMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverExceptionMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolveGetResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_GET_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolvePostResponse method, of class RestClientResponseResolver.
     * null response exception mapResponse
     */
    @Test
    public void testResolvePostResponseNullResponseExceptionMapResponse() {
        System.out.println("testResolvePostResponseNullResponseExceptionMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverExceptionMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolvePostResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_POST_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolvePutResponse method, of class RestClientResponseResolver.
     * null response exception mapResponse
     */
    @Test
    public void testResolvePutResponseNullResponseExceptionMapResponse() {
        System.out.println("testResolvePutResponseNullResponseExceptionMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverExceptionMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolvePutResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_PUT_FAILURE.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolveDeleteResponse method, of class RestClientResponseResolver.
     * null response exception mapResponse
     */
    @Test
    public void testResolveDeleteResponseNullResponseExceptionMapResponse() {
        System.out.println("testResolveDeleteResponseNullResponseExceptionMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverExceptionMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolveDeleteResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_DELETE_FAILURE.getErrorCode(), errorCode);
    }

    /**
     * Test of resolveGetResponse method, of class RestClientResponseResolver.
     * success exception mapResponse
     */
    @Test
    public void testResolveGetResponseSuccessExceptionMapResponse() {
        System.out.println("testResolveGetResponseSuccessExceptionMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverExceptionMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolveGetResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolvePostResponse method, of class RestClientResponseResolver.
     * success exception mapResponse
     */
    @Test
    public void testResolvePostResponseSuccessWithContentExceptionMapResponse() {
        System.out.println("testResolvePostResponseSuccessWithContentExceptionMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverExceptionMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolvePostResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.CREATED).build(), Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolvePostResponse method, of class RestClientResponseResolver.
     * success exception mapResponse
     */
    @Test
    public void testResolvePostResponseSuccessNoContentExceptionResponse() {
        System.out.println("testResolvePostResponseSuccessNoContentExceptionResponse");
        restClientResponseResolverMockUp.initializeResponseResolverExceptionMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolvePostResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.NO_CONTENT).build(), Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolvePutResponse method, of class RestClientResponseResolver.
     * success exception mapResponse
     */
    @Test
    public void testResolvePutResponseSuccessExceptionResponse() {
        System.out.println("testResolvePutResponseSuccessExceptionResponse");
        restClientResponseResolverMockUp.initializeResponseResolverExceptionMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolvePutResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolvePutResponse method, of class RestClientResponseResolver.
     * success exception mapResponse
     */
    @Test
    public void testResolvePutResponseSuccessNoContentExceptionMapResponse() {
        System.out.println("testResolvePutResponseSuccessNoContentExceptionMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverExceptionMapResponseMockUp();
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "resolvePutResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.NO_CONTENT).build(), Map.class);
        Assert.assertEquals("Expected null result ", null, result);
    }
    
    /**
     * Test of resolveDeleteResponse method, of class RestClientResponseResolver.
     * success exception mapResponse
     */
    @Test
    public void testResolveDeleteResponseAcceptedExceptionMapResponse() {
        System.out.println("testResolveDeleteResponseAcceptedExceptionMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverExceptionMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolveDeleteResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.ACCEPTED).build(), Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR.getErrorCode(), errorCode);
    }
    
    /**
     * Test of resolveDeleteResponse method, of class RestClientResponseResolver.
     * success exception mapResponse
     */
    @Test
    public void testResolveDeleteResponseOkExceptionMapResponse() {
        System.out.println("testResolveDeleteResponseOkExceptionMapResponse");
        restClientResponseResolverMockUp.initializeResponseResolverExceptionMapResponseMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "resolveDeleteResponse",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR.getErrorCode(), errorCode);
    }
    
    /**
     * Test of mapResponseEntity method, of class RestClientResponseResolver.
     * null response
     */
    @Test
    public void testMapResponseEntityNullResponse() {
        System.out.println("testMapResponseEntityNullResponse");
        restClientResponseResolverMockUp.initializeMapResponseEntitySuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "mapResponseEntity",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR.getErrorCode(), errorCode);
    }
    
    /**
     * Test of mapResponseEntity method, of class RestClientResponseResolver.
     * null response null responseClass
     */
    @Test
    public void testMapResponseEntityNullResponseNullResponseClass() {
        System.out.println("testMapResponseEntityNullResponseNullResponseClass");
        restClientResponseResolverMockUp.initializeMapResponseEntitySuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "mapResponseEntity",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), null, null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR.getErrorCode(), errorCode);
    }
    
    /**
     * Test of mapResponseEntity method, of class RestClientResponseResolver.
     * null responseClass
     */
    @Test
    public void testMapResponseEntityNullResponseClass() {
        System.out.println("testMapResponseEntityNullResponseClass");
        restClientResponseResolverMockUp.initializeMapResponseEntitySuccessMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "mapResponseEntity",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), null);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR.getErrorCode(), errorCode);
    }
    
    /**
     * Test of mapResponseEntity method, of class RestClientResponseResolver.
     * success response
     */
    @Test
    public void testMapResponseEntitySuccessResponse() {
        System.out.println("testMapResponseEntitySuccessResponse");
        restClientResponseResolverMockUp.initializeMapResponseEntitySuccessMockUp();
        ObjectMapper objectMapper = new ObjectMapper().enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);
        List<Map> result = Deencapsulation.invoke(restClientResponseResolver, "mapResponseEntity",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                objectMapper, Response.status(Response.Status.OK).entity(restClientResponseResolverMockUp.getScheduleResponseMap()).build(), Map.class);
        Assert.assertEquals("Expected to find scac1001 in defined map result", "scac1001", result.get(0).get("scac"));
    }
    
    /**
     * Test of mapResponseEntity method, of class RestClientResponseResolver.
     * null response.readEntity()
     */
    @Test
    public void testMapResponseEntityNullResponseReadEntity() {
        System.out.println("testMapResponseEntityNullResponseReadEntity");
        restClientResponseResolverMockUp.initializeMapResponseEntityExceptionMockUp();
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientResponseResolver, "mapResponseEntity",
                new Class<?>[] {ObjectMapper.class, Response.class, Class.class},
                new ObjectMapper(), Response.status(Response.Status.OK).build(), Map.class);
        } catch(MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ", MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESPONSE_MAPPING_ERROR.getErrorCode(), errorCode);
    }
}
