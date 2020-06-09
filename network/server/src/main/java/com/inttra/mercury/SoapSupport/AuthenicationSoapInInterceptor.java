package com.inttra.mercury.SoapSupport;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.MercuryAuthorizer;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.providers.oauth.OAuthProvider;
import lombok.extern.slf4j.Slf4j;
import org.apache.cxf.binding.soap.SoapMessage;
import org.apache.cxf.binding.soap.interceptor.EndpointSelectionInterceptor;
import org.apache.cxf.binding.soap.interceptor.ReadHeadersInterceptor;
import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.apache.cxf.security.SecurityContext;
import org.apache.cxf.transport.http.AbstractHTTPDestination;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.security.Principal;

/**
 * SoapInInterceptor to for Authenitication.
 * This interceptor will check for "securityKey" header under soap:Headers.
 * This key is used as auhtoken to validate.
 */
@Slf4j
public class AuthenicationSoapInInterceptor extends AbstractPhaseInterceptor<SoapMessage> {
    private final String SECURITY_KEY = "securityKey";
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
        log.debug("Authenication - Ininterceptor started");

        if (soapMessage == null) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        String securityKey = getSecurityKey(soapMessage);
        if (Strings.isNullOrEmpty(securityKey)) {
            throw new WebApplicationException("No Security Key", Response.Status.UNAUTHORIZED);
        }

        Token token = oAuthProvider.validateToken(securityKey, ROOT_PATH);
        if (token == null || !token.isValid()) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        SecurityContext securityContext = createPrincipalContext(securityKey, ROOT_PATH);
        soapMessage.put(SecurityContext.class, securityContext);

        log.debug("Authenication - Ininterceptor ended");
    }

    private String getSecurityKey(SoapMessage soapMessage) {
        HttpServletRequest request = (HttpServletRequest) soapMessage.get(AbstractHTTPDestination.HTTP_REQUEST);
        if (request != null) {
            return request.getHeader(SECURITY_KEY);
        }
        return null;
    }

    private SecurityContext createPrincipalContext(String authToken, String path) {
        return createSecurityContext(oAuthProvider.getInttraPrincipal(authToken, path,null, null));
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
        };
    }
}
