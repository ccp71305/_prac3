package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Joiner;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.*;
import com.inttra.mercury.auth.providers.inttra.ClientService;
import com.inttra.mercury.auth.providers.inttra.EntitlementsService;
import com.inttra.mercury.auth.providers.inttra.TokenService;
import com.inttra.mercury.auth.providers.inttra.UserService;
import com.inttra.mercury.auth.providers.okta.OktaAuthenticator;
import com.inttra.mercury.auth.providers.ptui.PtuiAuthenticator;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import java.io.IOException;
import java.net.URI;

/**
 * {@inheritDoc}
 */
@Singleton
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class AuthResource {

    public static final String CLIENT_CREDENTIALS = "client_credentials";
    public static final String SESSION_KEY = "session_key";
    public static final String PASSWORD = "password";
    public static final String PARTNER_ODEX = "odex";

    public static final String TOKEN_TYPE_BEARER = "Bearer";

    private final URI odexRedirectURL;
    private final ClientService clientService;
    private final TokenService tokenService;
    private final PtuiAuthenticator ptuiAuthenticator;
    private final OktaAuthenticator oktaAuthenticator;
    private final EntitlementsService entitlementsService;
    private final UserService userService;

    @Inject
    public AuthResource(ApplicationConfiguration applicationConfiguration, ClientService clientService, TokenService tokenService, PtuiAuthenticator ptuiAuthenticator, OktaAuthenticator oktaAuthenticator, EntitlementsService entitlementsService, UserService userService) {
        this.clientService = clientService;
        this.tokenService = tokenService;
        this.ptuiAuthenticator = ptuiAuthenticator;
        this.oktaAuthenticator = oktaAuthenticator;
        this.odexRedirectURL = UriBuilder.fromUri(applicationConfiguration.getPartnerDetails().getPartnerURL()).build();
        this.entitlementsService = entitlementsService;
        this.userService = userService;
    }

    @GET
    @Timed
    public Token authenticate(@HeaderParam("client_id") String client_id,
                              @HeaderParam("client_secret") String client_secret,
                              @HeaderParam("username") String username,
                              @HeaderParam("password") String password,
                              @NotNull @HeaderParam("grant_type") String grant_type,
                              @HeaderParam("code") String code){
        if (grant_type.equals(CLIENT_CREDENTIALS)) {
            Client client = clientService.validateCredentials(client_id, client_secret, grant_type);
            Token token = tokenService.generateToken(client, CLIENT_CREDENTIALS,null);
            if (client.getRoles() != null) {
                token.setScope(Joiner.on(" ").join(client.getRoles()));
            }
            return token;
        } else if (grant_type.equals(SESSION_KEY)) {
            if (Strings.isNullOrEmpty(code)) {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
            User user = ptuiAuthenticator.authenticate(code);
            Token token = tokenService.generateToken(user, SESSION_KEY, getUserJson(user));
            token.setScope(Joiner.on(" ").join(user.getRoles()));
            return token;
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    public Token authenticate(AuthRequest authRequest) {
        if (authRequest.getGrantType() == null || (!authRequest.getGrantType().equals(PASSWORD)) ||
                Strings.isNullOrEmpty(authRequest.getUsername()) || Strings.isNullOrEmpty(authRequest.getPassword())) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        User user = oktaAuthenticator.loginUser(authRequest.getUsername(), authRequest.getPassword());
        Client client = clientService.validateCredentials(authRequest.getClientId(), authRequest.getClientSecret(), PASSWORD);
        return tokenService.generateToken(client, PASSWORD, getUserJson(user));
    }

    @GET
    @Timed
    @Path("/token")
    public Token exchangeOktaSessionTokenForNetworkToken(@QueryParam("sessionToken") String sessionToken) {
        User user = oktaAuthenticator.validateSessionToken(sessionToken);
        User inttraUser = userService.getUser(user.getLoginName());
        Token token = tokenService.generateToken(inttraUser, PASSWORD, null);
        if (inttraUser.getRoles() != null) {
            token.setScope(Joiner.on(" ").join(inttraUser.getRoles()));
        }
        return token;
    }

    @GET
    @Timed
    @Path("/principal")
    public InttraPrincipal getPrincipal(@HeaderParam("Authorization") String access_token) {
        Token token = tokenService.validateToken(access_token);
        if (!Strings.isNullOrEmpty(token.getClientId()) && token.getGrantType().equals(CLIENT_CREDENTIALS)) {
            return clientService.getClient(token.getClientId());
        } else if (!(token.getUserId() == 0) && (token.getGrantType().equals(PASSWORD) )) {
            return userService.getUser(token.getUserId());
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @GET
    @Timed
    @Path("/validate")
    public Token validateToken(@HeaderParam("Authorization") String access_token, @HeaderParam("rootPath") String rootPath) {
        Token token = tokenService.validateToken(access_token);
        if (!Strings.isNullOrEmpty(token.getClientId()) && token.getGrantType().equals(CLIENT_CREDENTIALS)) {
            checkEntitlementAndRoles(rootPath, token, clientService.getClient(token.getClientId()));
        } else if (!(token.getUserId() == 0) && (token.getGrantType().equals(PASSWORD) )) {
            checkEntitlementAndRoles(rootPath, token, userService.getUser(token.getUserId()));
        } else if (token.getGrantType().equals(SESSION_KEY)) {
            entitlementsService.checkEntitlementsForSessionKeyGrant(rootPath);
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        return token;
    }

    @GET
    @Timed
    @Path("/sso")
    public String sso(@HeaderParam("referer") String origin, @HeaderParam("Authorization") String authorization, @QueryParam("partner") String partner) {
        if (Strings.isNullOrEmpty(partner) || Strings.isNullOrEmpty(authorization)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        Token token = tokenService.validateToken(authorization);
        Client client = clientService.validateCredentials(partner, null, "");
        if (null != client && client.getStatus().equals("Active")) {
            Token oneTimeToken = tokenService.generateToken(client, SESSION_KEY, token.getUserDetails());
            return "{\"partnerUrl\": \"" + odexRedirectURL + "?authcode=" + oneTimeToken.getAccessToken() + "\"}";
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    @GET
    @Timed
    @Path("/validate-user")
    public User validateUser(@HeaderParam("Authorization") String authorization) {
        if (!Strings.isNullOrEmpty(authorization)) {
            String access_token = authorization.contains(TOKEN_TYPE_BEARER)?authorization.substring(7):authorization;
            Token token = tokenService.getToken(access_token);

            tokenService.invalidateToken(authorization);

            if (token.getGrantType().equals(SESSION_KEY)) {
                return getUserFromToken(token);
            } else {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Timed
    @Path(("/invalidate"))
    public void invalidateToken(@HeaderParam("Authorization") String authorization) {
        tokenService.invalidateToken(authorization);
    }

    private User getUserFromToken(Token token){
        try {
            if (token.getUserDetails() != null) {
                User user = new ObjectMapper().readValue(token.getUserDetails(), User.class);
                if (PARTNER_ODEX.equals(token.getClientId())) {
                    return mapOdexUserResponse(user);
                } else {
                    return user;
                }
            } else {
                throw new WebApplicationException(Response.Status.NO_CONTENT);
            }
        } catch (IOException ioe) {
            log.error("User Info Parse Exception", ioe);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    private User mapOdexUserResponse(User user) {
        return User.builder().companyId(user.getCompanyId()).firstName(user.getFirstName()).surName(user.getSurName())
              .primaryPhone(user.getPrimaryPhone()).emailAddress(user.getEmailAddress()).build();
    }

    private String getUserJson(User user) {
        final ObjectMapper mapper = new ObjectMapper();
        String userJson;
        try {
            userJson = mapper.writeValueAsString(user);
        } catch (JsonProcessingException e) {
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
        return userJson;
    }

    private void checkEntitlementAndRoles(String rootPath, Token token, InttraPrincipal inttraPrincipal) {
        if (inttraPrincipal == null) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else {
            entitlementsService.checkEntitlements(inttraPrincipal.getNetworkParticipantId(), rootPath);
        }
        if (inttraPrincipal.getRoles() != null && inttraPrincipal.getRoles().size() > 0) {
            token.setScope(Joiner.on(" ").join(inttraPrincipal.getRoles()));
        } else {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }
    }
}
