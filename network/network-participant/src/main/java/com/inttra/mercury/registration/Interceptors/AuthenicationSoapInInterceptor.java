package com.inttra.mercury.registration.Interceptors;

import com.google.inject.Inject;
import com.inttra.mercury.auth.MercuryAuthorizer;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.oauth.OAuthProvider;
import lombok.extern.slf4j.Slf4j;
import org.apache.cxf.binding.soap.SoapMessage;
import org.apache.cxf.binding.soap.interceptor.EndpointSelectionInterceptor;
import org.apache.cxf.binding.soap.interceptor.ReadHeadersInterceptor;
import org.apache.cxf.headers.Header;
import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.w3c.dom.Element;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import javax.xml.namespace.QName;
import java.security.Principal;
import java.util.List;
import java.util.Objects;

import static com.inttra.mercury.auth.AuthenticationFilter.AUTHORIZATION_CODE;
import static com.inttra.mercury.auth.AuthenticationFilter.CLIENT_CREDENTIALS;
import static com.inttra.mercury.auth.AuthenticationFilter.RESOURCE_OWNER;
import static com.inttra.mercury.auth.AuthenticationFilter.SESSION_KEY;

/**
 * SoapInInterceptor to for Authenitication.
 * This interceptor will check for "securityKey" header under soap:Headers.
 * This key is used as auhtoken to validate.
 */
@Slf4j
public class AuthenicationSoapInInterceptor extends AbstractPhaseInterceptor<SoapMessage> {
    private final QName SECURITYKEY_QNAME = new QName("", "securityKey", "");
    private OAuthProvider oAuthProvider;
    private MercuryAuthorizer mercuryAuthorizer;
    private static final String ROOT_PATH = "network";

    @Inject
    public AuthenicationSoapInInterceptor(MercuryAuthorizer mercuryAuthorizer, OAuthProvider oAuthProvider) {
        super(Phase.READ);
        this.addAfter(ReadHeadersInterceptor.class.getName());
        this.addAfter(EndpointSelectionInterceptor.class.getName());
        this.mercuryAuthorizer = mercuryAuthorizer;
        this.oAuthProvider = oAuthProvider;
    }

    @Override
    public void handleMessage(SoapMessage soapMessage) throws Fault {
        log.info("Authenication - Ininterceptor started");
        String securityKey = getSecurityKey(soapMessage.getHeaders());
        Token token = oAuthProvider.validateToken(securityKey, ROOT_PATH);
        if (token == null || !token.isValid()) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        SecurityContext securityContext = createPrincipalContext(securityKey, token, ROOT_PATH);
        soapMessage.put(SecurityContext.class, securityContext);
        log.info("Authenication - Ininterceptor ended");
    }

    private String getSecurityKey(List<Header> soapHeaders) {
        if (soapHeaders == null || soapHeaders.isEmpty()) {
            return null;
        }
        return soapHeaders.stream()
                .filter(Objects::nonNull)
                .filter(header -> SECURITYKEY_QNAME.equals(header.getName()))
                .filter(header -> header.getObject() instanceof Element)
                .map(header -> (Element) header.getObject())
                .filter(element -> element.hasChildNodes())
                .findFirst()
                .map(element -> element.getFirstChild().getNodeValue())
                .orElse(null);
    }

    private SecurityContext createPrincipalContext(String authToken, Token token, String path) {
        String grantType = token.getGrantType();

        switch (grantType) {
            case SESSION_KEY:
                return createSecurityContext(oAuthProvider.getUserInfo(authToken));

            case RESOURCE_OWNER:
            case AUTHORIZATION_CODE:
                return createSecurityContext(oAuthProvider.getInttraPrincipal(authToken, User.class, null, null));

            case CLIENT_CREDENTIALS:
                return createSecurityContext(oAuthProvider.getInttraPrincipal(authToken, Client.class, null, null));

            default:
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private SecurityContext createSecurityContext(InttraPrincipal inttraPrincipal) {
        return new SecurityContext() {
            @Override
            public Principal getUserPrincipal() {
                return inttraPrincipal;
            }

            @Override
            public boolean isUserInRole(String role) {
                return mercuryAuthorizer.authorize(inttraPrincipal, role);
            }

            @Override
            public boolean isSecure() {
                return false;
            }

            @Override
            public String getAuthenticationScheme() {
                return SecurityContext.BASIC_AUTH;
            }
        };
    }
}
