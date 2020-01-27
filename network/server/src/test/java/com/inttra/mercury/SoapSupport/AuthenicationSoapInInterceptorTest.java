package com.inttra.mercury.SoapSupport;

import com.inttra.mercury.auth.MercuryAuthorizer;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.providers.oauth.OAuthProvider;
import org.apache.cxf.binding.soap.SoapMessage;
import org.apache.cxf.headers.Header;
import org.joda.time.DateTime;
import org.junit.Before;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.ws.rs.WebApplicationException;
import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilderFactory;
import java.util.Arrays;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AuthenicationSoapInInterceptorTest {

    private OAuthProvider oAuthProvider = mock(OAuthProvider.class);
    private MercuryAuthorizer mercuryAuthorizer = mock(MercuryAuthorizer.class);
    private AuthenicationSoapInInterceptor inInterceptor;
    private Header authorizedHeader;
    private Header unAuthorizedHeader;
    private static String SECURITY_KEY = "securityKey";

    @Before
    public void setUp() throws Exception {
        QName securityKey = new QName("", SECURITY_KEY, "");
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element textElement = doc.createElement(SECURITY_KEY);
        textElement.appendChild(doc.createTextNode(UUID.randomUUID().toString()));
        authorizedHeader = new Header(securityKey, textElement);
        unAuthorizedHeader = new Header(securityKey, "");
        inInterceptor = new AuthenicationSoapInInterceptor(mercuryAuthorizer, oAuthProvider);
        Token token = Token.builder()
                .accessToken(UUID.randomUUID().toString())
                .grantType("client_credentials")
                .tokenExpiryType("InactivityTimeout")
                .tokenTtl(10000)
                .tokenLastAccessUtc(DateTime.now().toDate())
                .build();
        when(oAuthProvider.validateToken(anyString(), anyString())).thenReturn(token);

    }

    @Test
    public void handleMessage() {
        SoapMessage soapMessage = mock(SoapMessage.class);
        when(soapMessage.getHeaders()).thenReturn(Arrays.asList(authorizedHeader));
        inInterceptor.handleMessage(soapMessage);
    }

    @Test(expected = WebApplicationException.class)
    public void handleMessageUnAuthorized() {
        SoapMessage soapMessage = mock(SoapMessage.class);
        when(soapMessage.getHeaders()).thenReturn(Arrays.asList(unAuthorizedHeader));
        inInterceptor.handleMessage(soapMessage);
    }
}
