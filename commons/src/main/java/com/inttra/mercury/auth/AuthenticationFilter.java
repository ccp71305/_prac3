package com.inttra.mercury.auth;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.providers.oauth.OAuthProvider;
import com.inttra.mercury.auth.providers.ptui.PtuiAuthenticator;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Priority;
import javax.ws.rs.Priorities;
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
@Priority(Priorities.AUTHENTICATION)
@Slf4j
public class AuthenticationFilter implements ContainerRequestFilter {

    public static final String SESSION_KEY = "session_key";

    private OAuthProvider oAuthProvider;
    private PtuiAuthenticator ptuiAuthenticator;
    private MercuryAuthorizer mercuryAuthorizer;

    @Inject
    public AuthenticationFilter(PtuiAuthenticator ptuiAuthenticator, MercuryAuthorizer mercuryAuthorizer, OAuthProvider oAuthProvider) {
        this.mercuryAuthorizer = mercuryAuthorizer;
        this.oAuthProvider = oAuthProvider;
        this.ptuiAuthenticator = ptuiAuthenticator;
    }

    @Override
    public void filter(ContainerRequestContext containerRequestContext) {
        String path = containerRequestContext.getUriInfo().getRequestUri().getPath();

        // TODO : Change to DynamicFeature or equivalent (Annotation based)
        if ("/oceanschedules/services/ping".equals(path) || "/network/services/ping".equals(path)
              || "/network/auth".equals(path) || "/network/auth/validate".equals(path)) {
            return;
        }

        try {
            String authToken = containerRequestContext.getHeaderString("Authorization");
            if (!Strings.isNullOrEmpty(authToken)) {
                String token_type = authToken.substring(0, 6);
                String access_token = authToken.substring(7);

                Token token = validateToken(token_type, access_token);
                loadUserInfo(containerRequestContext, access_token, token);
            } else {
                //TODO: Uncomment when implementation is complete
                // throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        } catch (StringIndexOutOfBoundsException sbe) {
            log.error("Token Validation Failed", sbe);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }


        //TODO: Need to remove below block once Web Client moves to OAuth Implementation
        try {
            Cookie sessionKeyCookie = containerRequestContext.getCookies().get("SESSION_KEY_MERCURY");
            log.debug("Session key cookie: {}", sessionKeyCookie);

            if (sessionKeyCookie == null) {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }

            // authenticate and update security context
            User user = ptuiAuthenticator.authenticate(sessionKeyCookie.getValue());
            containerRequestContext.setSecurityContext(createSecurityContext(user));
        } catch (Throwable e) {
            // TODO : remove the exception handling and mock up security context
            log.error("Cookie Authentication failure");
            containerRequestContext.setSecurityContext(mockedSecurityContext());
        }
    }

    private void loadUserInfo(ContainerRequestContext containerRequestContext, String access_token, Token token) {
        try {
            if (token.getGrantType().equals(SESSION_KEY)) {
                User user = oAuthProvider.getUserInfo(access_token);
                containerRequestContext.setSecurityContext(createSecurityContext(user));
            }
        } catch (Throwable e) {
            // TODO : remove the exception handling and mock up security context
            log.error("Cookie Authentication failure");
            containerRequestContext.setSecurityContext(mockedSecurityContext());
        }
    }

    private Token validateToken(String token_type, String access_token) {
        if ("Bearer".equals(token_type) && (!Strings.isNullOrEmpty(access_token))) {
            Token token = oAuthProvider.getToken(access_token);

            if (null == token || !oAuthProvider.isTokenValid(token)) {
                System.out.println(token.getAccessToken());
                log.error("Token Validation Failed");
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            } else {
                return token;
            }
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private SecurityContext createSecurityContext(User user) {
        return new SecurityContext() {
            @Override
            public Principal getUserPrincipal() {
                return user;
            }

            @Override
            public boolean isUserInRole(String role) {
                return mercuryAuthorizer.authorize(user, role);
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

    // TODO: remove this later
    private SecurityContext mockedSecurityContext() {
        return createSecurityContext(User.builder().userId(802287)
                .firstName("FirstNameMocked")
                .surName("LastNameMocked")
                .loginName("CU2000")
                .build());
    }
}
