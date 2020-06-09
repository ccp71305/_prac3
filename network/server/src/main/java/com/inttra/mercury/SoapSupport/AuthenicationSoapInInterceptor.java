package com.inttra.mercury.SoapSupport;

import com.google.inject.Inject;
import com.inttra.mercury.auth.MercuryAuthorizer;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.providers.oauth.OAuthProvider;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;
import org.apache.cxf.binding.soap.SoapMessage;
import org.apache.cxf.binding.soap.interceptor.EndpointSelectionInterceptor;
import org.apache.cxf.binding.soap.interceptor.ReadHeadersInterceptor;
import org.apache.cxf.headers.Header;
import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.phase.AbstractPhaseInterceptor;
import org.apache.cxf.phase.Phase;
import org.apache.cxf.security.SecurityContext;
import org.apache.cxf.transport.http.AbstractHTTPDestination;
import org.w3c.dom.Element;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.xml.namespace.QName;
import java.security.Principal;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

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

        // Test
        HttpServletRequest request = (HttpServletRequest) soapMessage.get(AbstractHTTPDestination.HTTP_REQUEST);
        log.info("get http request");
        log.info(JsonSupport.toJson(request));
        if (request != null && request.getHeaderNames() != null) {
            Collections.list(request.getHeaderNames()).stream().forEach(headerName ->
                    log.info("Header: " + headerName + " : " + request.getHeader(headerName)));
        }


        Token token = oAuthProvider.validateToken(securityKey, ROOT_PATH);
        if (token == null || !token.isValid()) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        SecurityContext securityContext = createPrincipalContext(securityKey, ROOT_PATH);
        soapMessage.put(SecurityContext.class, securityContext);

        log.info("Authenication - Ininterceptor ended");
    }

    private String getSecurityKey(List<Header> soapHeaders) {
        log.info("Get Security Call");
        if (soapHeaders == null || soapHeaders.isEmpty()) {
            return null;
        }

        log.info("SoapHeaders count : " + soapHeaders.size());

        log.info(JsonSupport.toJson(soapHeaders));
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
