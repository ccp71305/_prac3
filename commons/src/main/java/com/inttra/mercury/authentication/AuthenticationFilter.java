package com.inttra.mercury.authentication;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.config.ApplicationConfiguration;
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

    /**
     * Authenticator used for validate user session
     */
    private PtuiAuthenticator ptuiAuthenticator;

    /**
     * Authorizer used for check the privilege for a specific role
     */
    private PtuiAuthorizer ptuiAuthorizer;

    private boolean securityContextMocked;

    @Inject
    public AuthenticationFilter(PtuiAuthenticator ptuiAuthenticator, PtuiAuthorizer ptuiAuthorizer, ApplicationConfiguration applicationConfiguration) {
        this.ptuiAuthenticator = ptuiAuthenticator;
        this.ptuiAuthorizer = ptuiAuthorizer;
        this.securityContextMocked = applicationConfiguration.getSecurityResources().isSecurityContextMocked();
    }

    @Override
    public void filter(ContainerRequestContext containerRequestContext) {
        // TODO : make this into configuration file
        String path = containerRequestContext.getUriInfo().getRequestUri().getPath();
        if ("/oceanschedules/services/ping".equals(path) || "/network/services/ping".equals(path)) {
            return;
        }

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
            log.error("Authentication failure happens", e);
            containerRequestContext.setSecurityContext(mockedSecurityContext());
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
                return ptuiAuthorizer.authorize(user, role);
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
