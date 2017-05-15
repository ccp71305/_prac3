package com.inttra.mercury.authentication;

import com.google.inject.Inject;
import com.google.inject.Singleton;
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

    private PtuiAuthenticator ptuiAuthenticator;

    private PtuiAuthorizer ptuiAuthorizer;

    @Inject
    public AuthenticationFilter(PtuiAuthenticator ptuiAuthenticator, PtuiAuthorizer ptuiAuthorizer) {
        this.ptuiAuthenticator = ptuiAuthenticator;
        this.ptuiAuthorizer = ptuiAuthorizer;
    }

    @Override
    public void filter(ContainerRequestContext containerRequestContext) {
        Cookie sessionKeyCookie = containerRequestContext.getCookies().get("SESSION_KEY");
        log.debug("Session key cookie: {}", sessionKeyCookie);
        if (sessionKeyCookie == null) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        // authenticate and update security context
        User user = ptuiAuthenticator.authenticate(sessionKeyCookie.getValue());
        containerRequestContext.setSecurityContext(new SecurityContext() {
            @Override
            public Principal getUserPrincipal() {
                return user;
            }

            @Override
            public boolean isUserInRole(String role) { return ptuiAuthorizer.authorize(user, role); }

            @Override
            public boolean isSecure() {
                return false;
            }

            @Override
            public String getAuthenticationScheme() {
                return SecurityContext.BASIC_AUTH;
            }
        });
    }


}
