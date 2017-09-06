package com.inttra.mercury.oceanschedules.restclient;

import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.exception.MercurySecurityException;
import javax.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Unit tests for the RestClientErrorResolver class
 *
 */
@Slf4j
@RunWith(JMockit.class)
public class RestClientErrorResolverTest {

    private final RestClientErrorResolver restClientErrorResolver;
    private final RestClientErrorResolverMockUp restClientErrorResolverMockUp;

    public RestClientErrorResolverTest() {
        restClientErrorResolver = new RestClientErrorResolver();
        restClientErrorResolverMockUp = new RestClientErrorResolverMockUp();
    }

    /**
     * Test of checkErrorResponse method, of class RestClientErrorResolver. null response
     */
    @Test
    public void testCheckErrorResponseNull() {
        System.out.println("checkErrorResponseNull");
        restClientErrorResolverMockUp.initializeCheckErrorResponseSuccessMockUp();
        int errorCode = 999999999;
        try {
            restClientErrorResolver.checkErrorResponse(null);
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_UNKNOWN_ERROR.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of checkErrorResponse method, of class RestClientErrorResolver. client error status
     * invoked handleClientError
     */
    @Test
    public void testCheckErrorResponseClientError() {
        System.out.println("testCheckErrorResponseClientError");
        restClientErrorResolverMockUp.initializeCheckErrorResponseSuccessClientErrorMockUp();
        for (int x = 400; x < 500; x++) {
            restClientErrorResolver.checkErrorResponse(Response.status(x).build());
        }
    }

    /**
     * Test of checkErrorResponse method, of class RestClientErrorResolver. server error status
     * invoked handleServerError
     */
    @Test
    public void testCheckErrorResponseServerError() {
        System.out.println("testCheckErrorResponseServerError");
        restClientErrorResolverMockUp.initializeCheckErrorResponseSuccessServerErrorMockUp();
        for (int x = 500; x < 600; x++) {
            restClientErrorResolver.checkErrorResponse(Response.status(x).build());
        }
    }

    /**
     * Test of checkErrorResponse method, of class RestClientErrorResolver. client error status
     * invoked handleClientError null
     */
    @Test
    public void testCheckErrorResponseHandleClientErrorException() {
        System.out.println("testCheckErrorResponseHandleClientErrorException");
        restClientErrorResolverMockUp.
                initializeCheckErrorResponseSuccessClientErrorExceptionMockUp();
        int errorCode = 999999999;
        try {
            restClientErrorResolver.checkErrorResponse(Response.status(Response.Status.BAD_REQUEST).
                    build());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_UNKNOWN_ERROR.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of checkErrorResponse method, of class RestClientErrorResolver. server error status
     * invoked handleClientError null
     */
    @Test
    public void testCheckErrorResponseHandleServerErrorException() {
        System.out.println("testCheckErrorResponseHandleServerErrorException");
        restClientErrorResolverMockUp.
                initializeCheckErrorResponseSuccessServerErrorExceptionMockUp();
        int errorCode = 999999999;
        try {
            restClientErrorResolver.checkErrorResponse(Response.status(
                    Response.Status.INTERNAL_SERVER_ERROR).build());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_UNKNOWN_ERROR.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of handleServerError method, of class RestClientErrorResolver. INTERNAL_SERVER_ERROR
     */
    @Test
    public void testHandleServerErrorInternalServerError() {
        System.out.println("testHandleServerErrorInternalServerError");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleServerError",
                    Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_ISE.getErrorCode(),
                errorCode);
    }

    /**
     * Test of handleServerError method, of class RestClientErrorResolver. NOT_IMPLEMENTED
     */
    @Test
    public void testHandleServerErrorNotImplemented() {
        System.out.println("testHandleServerErrorNotImplemented");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleServerError",
                    Response.Status.NOT_IMPLEMENTED.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_NOT_IMPLEMENTED.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of handleServerError method, of class RestClientErrorResolver. BAD_GATEWAY
     */
    @Test
    public void testHandleServerErrorBadGateway() {
        System.out.println("testHandleServerErrorBadGateway");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleServerError",
                    Response.Status.BAD_GATEWAY.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_BAD_GATEWAY.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of handleServerError method, of class RestClientErrorResolver. SERVICE_UNAVAILABLE
     */
    @Test
    public void testHandleServerErrorServiceUnavailable() {
        System.out.println("testHandleServerErrorServiceUnavailable");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleServerError",
                    Response.Status.SERVICE_UNAVAILABLE.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_SERVICE_UNAVAILABLE.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of handleServerError method, of class RestClientErrorResolver. GATEWAY_TIMEOUT
     */
    @Test
    public void testHandleServerErrorGatewayTimeout() {
        System.out.println("testHandleServerErrorGatewayTimeout");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleServerError",
                    Response.Status.GATEWAY_TIMEOUT.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_GATEWAY_TIMEOUT.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of handleServerError method, of class RestClientErrorResolver.
     * PROXY_AUTHENTICATION_REQUIRED
     */
    @Test
    public void testHandleServerErrorProxyAuthenticationRequired() {
        System.out.println("testHandleServerErrorGatewayTimeout");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleServerError",
                    Response.Status.PROXY_AUTHENTICATION_REQUIRED.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_NETWORK_AUTHENTICATION_REQUIRED.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of handleServerError method, of class RestClientErrorResolver. server UNKNOWN_ERROR
     */
    @Test
    public void testHandleServerErrorUnknown() {
        System.out.println("testHandleServerErrorUnknown");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleServerError",
                    Response.Status.HTTP_VERSION_NOT_SUPPORTED.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_UNKNOWN_ERROR.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of handleClientError method, of class RestClientErrorResolver. BAD_REQUEST
     */
    @Test
    public void testHandleClientErrorBadRequest() {
        System.out.println("testHandleClientErrorBadRequest");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleClientError",
                    Response.Status.BAD_REQUEST.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_BAD_REQUEST.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of handleClientError method, of class RestClientErrorResolver. UNAUTHORIZED
     */
    @Test
    public void testHandleClientErrorUnauthorized() {
        System.out.println("testHandleClientErrorUnauthorized");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleClientError",
                    Response.Status.UNAUTHORIZED.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_UNAUTHORIZED.getErrorCode(),
                errorCode);
    }

    /**
     * Test of handleClientError method, of class RestClientErrorResolver. FORBIDDEN
     */
    @Test
    public void testHandleClientErrorForbidden() {
        System.out.println("testHandleClientErrorForbidden");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleClientError",
                    Response.Status.FORBIDDEN.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercurySecurityException.MER_SEC_EX.MERCURY_RESOURCE_FORBIDDEN.getErrorCode(),
                errorCode);
    }

    /**
     * Test of handleClientError method, of class RestClientErrorResolver. NOT_FOUND
     */
    @Test
    public void testHandleClientErrorNotFound() {
        System.out.println("testHandleClientErrorNotFound");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleClientError",
                    Response.Status.NOT_FOUND.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_NOT_FOUND.getErrorCode(),
                errorCode);
    }

    /**
     * Test of handleClientError method, of class RestClientErrorResolver. UNSUPPORTED_MEDIA_TYPE
     */
    @Test
    public void testHandleClientErrorUnsupportedMediaType() {
        System.out.println("testHandleClientErrorUnsupportedMediaType");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleClientError",
                    Response.Status.UNSUPPORTED_MEDIA_TYPE.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_UNSUPPORTED_MEDIA_TYPE.
                        getErrorCode(), errorCode);
    }

    /**
     * Test of handleClientError method, of class RestClientErrorResolver. client UNKNOWN_ERROR
     */
    @Test
    public void testHandleClientErrorUnknownError() {
        System.out.println("testHandleClientErrorUnknownError");
        int errorCode = 999999999;
        try {
            Deencapsulation.invoke(restClientErrorResolver, "handleClientError",
                    Response.Status.HTTP_VERSION_NOT_SUPPORTED.getStatusCode());
        } catch (MercuryOSServiceException mse) {
            errorCode = mse.getErrorCode();
        }
        Assert.assertEquals("Expected exception type ",
                MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_UNKNOWN_ERROR.
                        getErrorCode(), errorCode);
    }
}
