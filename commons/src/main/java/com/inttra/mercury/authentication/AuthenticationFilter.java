package com.inttra.mercury.authentication;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.authentication.model.Token;
import com.inttra.mercury.authentication.model.User;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Priority;
import javax.ws.rs.Priorities;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.PreMatching;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.security.Principal;

@Singleton
@PreMatching
@Priority(Priorities.AUTHENTICATION)
@Slf4j
public class AuthenticationFilter implements ContainerRequestFilter {

    public static final String AUTHORIZATION_CODE = "authorization_code";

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

        // TODO : move URL's below into configuration file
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
    }

    private void loadUserInfo(ContainerRequestContext containerRequestContext, String access_token, Token token) {
        try {
            if (token.getGrantType().equals(AUTHORIZATION_CODE)) {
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
            boolean isTokenValid = oAuthProvider.validateToken(token);
            log.info("Token Validity: " + isTokenValid);

            if (!isTokenValid) {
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
