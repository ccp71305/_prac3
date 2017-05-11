package com.inttra.mercury.oceanschedules.restclient;

import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.test.MockUpBase;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;

/**
 * Handles the creation of mock objects used with the RestClientErrorResolverTest class
 * 
 */
public class RestClientErrorResolverMockUp extends MockUpBase {
    
    public RestClientErrorResolverMockUp() {
        
    }
    
    public void initializeCheckErrorResponseSuccessMockUp() {
        new MockUp<RestClientErrorResolver>() {
            @Mock
            void handleClientError(int httpStatusCode) { }
            @Mock
            void handleServerError(int httpStatusCode) { }
        };
    }
    
    public void initializeCheckErrorResponseSuccessClientErrorMockUp() {
        MockUp<RestClientErrorResolver> mockUp = new MockUp<RestClientErrorResolver>() {
            @Mock
            void handleClientError(int httpStatusCode) { }
            @Mock
            void handleServerError(int httpStatusCode) { }
        };
        new Expectations(mockUp) {{
            Deencapsulation.invoke(mockUp, "handleClientError", anyInt);
            times = 100;
        }};
    }
    
    public void initializeCheckErrorResponseSuccessClientErrorExceptionMockUp() {
        new MockUp<RestClientErrorResolver>() {
            @Mock
            void handleClientError(int httpStatusCode) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_UNKNOWN_ERROR);
            }
            @Mock
            void handleServerError(int httpStatusCode) { }
        };
    }
    
    public void initializeCheckErrorResponseSuccessServerErrorMockUp() {
        MockUp<RestClientErrorResolver> mockUp = new MockUp<RestClientErrorResolver>() {
            @Mock
            void handleClientError(int httpStatusCode) { }
            @Mock
            void handleServerError(int httpStatusCode) { }
        };
        new Expectations(mockUp) {{
            Deencapsulation.invoke(mockUp, "handleServerError", anyInt);
            times = 100;
        }};
    }
    
    public void initializeCheckErrorResponseSuccessServerErrorExceptionMockUp() {
        new MockUp<RestClientErrorResolver>() {
            @Mock
            void handleClientError(int httpStatusCode) { }
            @Mock
            void handleServerError(int httpStatusCode) {
                throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.REST_CLIENT_RESOURCE_UNKNOWN_ERROR);
            }
        };
    }
}
