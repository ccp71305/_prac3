package com.inttra.mercury.auth;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.oauth.OAuthProvider;
import com.inttra.mercury.auth.providers.ptui.PtuiAuthenticator;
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
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Singleton
@PreMatching
@Priority(2)
@Slf4j
public class AuthenticationFilter implements ContainerRequestFilter {

    public static final String CLIENT_CREDENTIALS = "client_credentials";
    public static final String SESSION_KEY = "session_key";
    public static final String RESOURCE_OWNER = "password";


    private OAuthProvider oAuthProvider;
    private MercuryAuthorizer mercuryAuthorizer;
    private PtuiAuthenticator ptuiAuthenticator;

    @Inject
    public AuthenticationFilter(MercuryAuthorizer mercuryAuthorizer, OAuthProvider oAuthProvider,
                                PtuiAuthenticator ptuiAuthenticator) {
        this.mercuryAuthorizer = mercuryAuthorizer;
        this.oAuthProvider = oAuthProvider;
        this.ptuiAuthenticator = ptuiAuthenticator;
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

        String authToken = containerRequestContext.getHeaderString("Authorization");
        String sudoCompanyId = containerRequestContext.getHeaderString("sudoCompanyId");
        String sudoModule = containerRequestContext.getHeaderString("sudoModule");

        if ("/network/ui-configuration".equals(path) && Strings.isNullOrEmpty(authToken)) {
            Cookie sessionKeyCookie = containerRequestContext.getCookies().get("SESSION_KEY_MERCURY");
            if (sessionKeyCookie == null) {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
            User user = ptuiAuthenticator.authenticate(sessionKeyCookie.getValue());
            containerRequestContext.setSecurityContext(createSecurityContext(user));
            return;
        }

        if (!Strings.isNullOrEmpty(authToken)) {
            Token token = oAuthProvider.validateToken(authToken, rootPath);
            if (token != null) {
                if (!("/network/auth/validate-user".equals(path) || "/network/auth/principal".equals(path)
                        || ("/auth/validate-user".equals(path) || "/auth/principal".equals(path)))) {
                    containerRequestContext.setSecurityContext(createPrincipalContext(authToken, token, path, sudoCompanyId, sudoModule));
                }
            } else {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private boolean isExemptedPath(ContainerRequestContext containerRequestContext, String path) {

        if ("OPTIONS".equalsIgnoreCase(containerRequestContext.getMethod())) {
            return true;
        }

        if (path != null && !path.isEmpty()) {
            if ("/network/auth".equals(path)
                    || "/network/auth/validate".equals(path)
                    || "/network/auth/token".equals(path)
                    || "/network/auth".equals(path)
                    || "/network/auth/users/password/reset".equals(path)
                    || "/network/auth/users/password/change".equals(path)
                    || "/auth".equals(path)
                    || "/auth/validate".equals(path)
                    || "/auth/token".equals(path)
                    || "/auth/users/activate".equals(path)
                    || "/auth/users/password/reset".equals(path)
                    || "/auth/users/password/change".equals(path)
                    || "/auth/users/password/validate".equals(path)
                    || "/network/ui-configuration/chatbot-config".equals(path)) {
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
        } else if (token.getGrantType().equals(RESOURCE_OWNER)) {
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
