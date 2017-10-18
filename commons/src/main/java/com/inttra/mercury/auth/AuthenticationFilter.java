package com.inttra.mercury.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.oauth.OAuthProvider;
import com.inttra.mercury.auth.providers.ptui.PtuiAuthenticator;

import java.security.Principal;
import javax.annotation.Priority;
import javax.ws.rs.Priorities;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.PreMatching;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;

import lombok.extern.slf4j.Slf4j;

@Singleton
@PreMatching
@Priority(Priorities.AUTHENTICATION)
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

        if ("/network/ui-configuration".equals(path)) {
            Cookie sessionKeyCookie = containerRequestContext.getCookies().get("SESSION_KEY_MERCURY");
            if (sessionKeyCookie == null) {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
            User user = ptuiAuthenticator.authenticate(sessionKeyCookie.getValue());
            containerRequestContext.setSecurityContext(createSecurityContext(user));
            return;
        }

        String authToken = containerRequestContext.getHeaderString("Authorization");
        if (!Strings.isNullOrEmpty(authToken)) {
            Token token = oAuthProvider.validateToken(authToken, rootPath);
            if (token != null) {
                loadPrincipalContext(containerRequestContext, authToken, token, path);
            } else {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private boolean isExemptedPath(ContainerRequestContext containerRequestContext, String path) {
        return "/oceanschedules/services/ping".equals(path)
              || "/network/services/ping".equals(path)
              || "/cam/services/ping".equals(path)
              || "/network/auth".equals(path)
              || "/network/auth/validate".equals(path)
              || "/network/auth/token".equals(path)
              || "OPTIONS".equalsIgnoreCase(containerRequestContext.getMethod());
    }

    private void loadPrincipalContext(ContainerRequestContext containerRequestContext, String authToken, Token token, String path) {
        try {
            if (!("/network/auth/validate-user".equals(path) || "/network/auth/principal".equals(path))) {
                if (token.getGrantType().equals(SESSION_KEY)) {
                    User user = oAuthProvider.getUserInfo(authToken);
                    if (user != null) {
                        containerRequestContext.setSecurityContext(createSecurityContext(user));
                    }
                } else if (token.getGrantType().equals(RESOURCE_OWNER)) {
                    User user = oAuthProvider.getInttraPrincipal(authToken, User.class);
                    if (user != null) {
                        containerRequestContext.setSecurityContext(createSecurityContext(user));
                    }
                } else if (token.getGrantType().equals(CLIENT_CREDENTIALS)) {
                    Client client = oAuthProvider.getInttraPrincipal(authToken, Client.class);
                    if (client != null) {
                        containerRequestContext.setSecurityContext(createSecurityContext(client));
                    }
                }
            }
        } catch (Throwable e) {
            log.error("Loading Security Context Failed: ", e);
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
