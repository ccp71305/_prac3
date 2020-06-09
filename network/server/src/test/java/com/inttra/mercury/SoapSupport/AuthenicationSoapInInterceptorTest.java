package com.inttra.mercury.SoapSupport;

import com.inttra.mercury.auth.MercuryAuthorizer;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.providers.oauth.OAuthProvider;
import org.apache.cxf.binding.soap.SoapMessage;
import org.apache.cxf.transport.http.AbstractHTTPDestination;
import org.joda.time.DateTime;
import org.junit.Before;
import org.junit.Test;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.WebApplicationException;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AuthenicationSoapInInterceptorTest {

    OAuthProvider oAuthProvider;
    private MercuryAuthorizer mercuryAuthorizer;
    private HttpServletRequest httpServletRequest;
    private AuthenicationSoapInInterceptor inInterceptor;
    private static String SECURITY_KEY = "securityKey";
    private static String AUTHENTICATION_KEY_STUB = "authenticationKey";

    @Before
    public void setUp() throws Exception {
        mercuryAuthorizer = mock(MercuryAuthorizer.class);
        oAuthProvider = mock(OAuthProvider.class);
        httpServletRequest = mock(HttpServletRequest.class);
        inInterceptor = new AuthenicationSoapInInterceptor(mercuryAuthorizer, oAuthProvider);
        Token token = Token.builder()
                .accessToken(UUID.randomUUID().toString())
                .grantType("client_credentials")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(10000)
                .tokenLastAccessUtc(DateTime.now().toDate())
                .build();
        when(oAuthProvider.validateToken(eq(AUTHENTICATION_KEY_STUB), anyString())).thenReturn(token);

    }

    @Test
    public void handleMessage() {
        SoapMessage soapMessage = mock(SoapMessage.class);
        when(httpServletRequest.getHeader(SECURITY_KEY)).thenReturn(AUTHENTICATION_KEY_STUB);
        when(soapMessage.get(AbstractHTTPDestination.HTTP_REQUEST)).thenReturn(httpServletRequest);
        inInterceptor.handleMessage(soapMessage);
    }

    @Test(expected = WebApplicationException.class)
    public void handleMessageUnAuthorized() {
        SoapMessage soapMessage = mock(SoapMessage.class);
        when(httpServletRequest.getHeader(SECURITY_KEY)).thenReturn("");
        when(soapMessage.get(AbstractHTTPDestination.HTTP_REQUEST)).thenReturn(httpServletRequest);
        inInterceptor.handleMessage(soapMessage);
    }
}
