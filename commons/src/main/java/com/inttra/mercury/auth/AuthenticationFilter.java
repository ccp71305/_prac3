package com.inttra.mercury.auth;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.oauth.OAuthProvider;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Priority;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.PreMatching;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.security.Principal;

@Singleton
@PreMatching
@Priority(2)
@Slf4j
public class AuthenticationFilter implements ContainerRequestFilter {

    public static final String CLIENT_CREDENTIALS = "client_credentials";
    public static final String SESSION_KEY = "session_key";
    public static final String RESOURCE_OWNER = "password";
    public static final String AUTHORIZATION_CODE = "authorization_code";

    private static final String TOKEN_COOKIE_KEY_STR = "TOKEN";

    private OAuthProvider oAuthProvider;
    private MercuryAuthorizer mercuryAuthorizer;

    @Inject
    public AuthenticationFilter(MercuryAuthorizer mercuryAuthorizer, OAuthProvider oAuthProvider) {
        this.mercuryAuthorizer = mercuryAuthorizer;
        this.oAuthProvider = oAuthProvider;
    }


    @Override
    public void filter(ContainerRequestContext containerRequestContext) {
        String path = containerRequestContext.getUriInfo().getRequestUri().getPath();
        String rootPath = path.split("/")[1];

        // TODO : Change to DynamicFeature or equivalent (Annotation based)
        // TODO: make ui-configuration webservice auth protected
        if (isExemptedPath(containerRequestContext, path)) {
            return;
        }

        // get authtoken from Authorization Headers
        String authToken = containerRequestContext.getHeaderString("Authorization");

        if(Strings.isNullOrEmpty(authToken)) {
            // check if cookies has authtoken
            if(containerRequestContext.getCookies() != null) {
                Cookie tokenCookie = containerRequestContext.getCookies().getOrDefault(TOKEN_COOKIE_KEY_STR, null);
                if(tokenCookie != null) {
                    authToken = tokenCookie.getValue();
                }
            }
        }

        Token token = null;
        if(isSamlIntegrationPath(path)) {
            /**
             * Bypass authcheck on following scenarios.
             * 1. authtoken is empty (required from external SP)
             * 2. authtoken is present but Token is either null or not valid.(Token expired, should be redirected to login page).
             */

            if(Strings.isNullOrEmpty(authToken)) {
                return;
            } else {
                token = oAuthProvider.getToken(authToken, rootPath);
                if(token == null || !token.isValid()) {
                    return;
                }
            }

        }

        String sudoCompanyId = containerRequestContext.getHeaderString("sudoCompanyId");
        String sudoModule = containerRequestContext.getHeaderString("sudoModule");

        if (!Strings.isNullOrEmpty(authToken)) {
            if(token == null) {
                token = oAuthProvider.validateToken(authToken, rootPath);
            }

            if (token != null) {
                if (!(("/auth/validate-user".equals(path) || "/auth/principal".equals(path)))) {
                    containerRequestContext.setSecurityContext(createPrincipalContext(authToken, token, path, sudoCompanyId, sudoModule));
                }
            } else {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    /**
     * The below list of urls are for Saml integration, which in the first attempt may not
     * have authtoken. Application (API endpoint) will redirect them to login page.
     * Once authenticated, they will return this filter with auth token.
     * @param path
     * @return
     */
    private boolean isSamlIntegrationPath(String path) {
        if ("/auth/saml/idp/redirect/singlelogout".equals(path)
                || "/auth/saml/idp/post/singlelogout".equals(path)
                || "/auth/saml/idp/redirect/singlesignonservice".equals(path)
                || "/auth/saml/idp/post/singlesignonservice".equals(path)
                || "/auth/saml/idp/singlesignonservice".equals(path)) {
            return true;
        }
        return false;
    }

    private boolean isExemptedPath(ContainerRequestContext containerRequestContext, String path) {

        if ("OPTIONS".equalsIgnoreCase(containerRequestContext.getMethod())) {
            return true;
        }

        if (path != null && !path.isEmpty()) {
            if ("/auth".equals(path)
                || "/auth/validate".equals(path)
                || "/auth/token".equals(path)
                || "/auth/users/activate".equals(path)
                || "/auth/users/password/reset".equals(path)
                || "/auth/users/password/change".equals(path)
                || "/auth/users/password/validate".equals(path)
                || "/network/ui-configuration/chatbot-config".equals(path)
                || "/auth/saml/idp/metadata".equals(path)
                || "/auth/saml/sp/metadata".equals(path)) {
                return true;
            }

            String basePath = containerRequestContext.getUriInfo().getBaseUri().getPath();
            String appPath = path.substring(basePath.length());
            if ("services/ping".equals(appPath) || "services/version".equals(appPath)
                    || "services/ping/".equals(appPath) || "services/version/".equals(appPath)
                    || "swagger.json".equals(appPath)) {
                return true;
            }
        }

        return false;
    }

    private SecurityContext createPrincipalContext(String authToken, Token token, String path, String sudoCompanyId, String sudoModule) {
        if (token.getGrantType().equals(SESSION_KEY)) {
            return createSecurityContext(oAuthProvider.getUserInfo(authToken));
        } else if (token.getGrantType().equals(RESOURCE_OWNER) || token.getGrantType().equals(AUTHORIZATION_CODE)) {
            return createSecurityContext(oAuthProvider.getInttraPrincipal(authToken, User.class, sudoCompanyId, sudoModule));
        } else if (token.getGrantType().equals(CLIENT_CREDENTIALS)) {
            return createSecurityContext(oAuthProvider.getInttraPrincipal(authToken, Client.class, sudoCompanyId, sudoModule));
        } else {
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
