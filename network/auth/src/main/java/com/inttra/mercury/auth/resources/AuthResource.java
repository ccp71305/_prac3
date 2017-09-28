package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.*;
import com.inttra.mercury.auth.persistence.ClientDao;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.auth.providers.okta.OktaAuthenticator;
import com.inttra.mercury.auth.providers.ptui.PtuiAuthenticator;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.extern.slf4j.Slf4j;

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
import java.security.SecureRandom;
import java.util.Calendar;
import java.util.Date;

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
    public static final String TOKEN_TYPE_BEARER = "Bearer";
    public static final String INACTIVITY_TIMEOUT = "InactivityTimeout";
    public static final String FIXED_TIMEOUT = "FixedTimeout";
    public static final String ONE_TIME_USE = "OneTimeUse";

    private final URI odexRedirectURL;
    private final ClientDao clientDao;
    private final TokenDao tokenDao;
    private final PtuiAuthenticator ptuiAuthenticator;
    private final OktaAuthenticator oktaAuthenticator;

    private javax.ws.rs.client.Client jerseyClient;

    protected static SecureRandom random = new SecureRandom();

    @Inject
    public AuthResource(ApplicationConfiguration applicationConfiguration, ClientDao clientDao, TokenDao tokenDao, PtuiAuthenticator ptuiAuthenticator, OktaAuthenticator oktaAuthenticator, javax.ws.rs.client.Client jerseyClient) {
        this.clientDao = clientDao;
        this.tokenDao = tokenDao;
        this.ptuiAuthenticator = ptuiAuthenticator;
        this.odexRedirectURL = UriBuilder.fromUri(applicationConfiguration.getPartnerDetails().getPartnerURL()).build();
        this.jerseyClient = jerseyClient;
        this.oktaAuthenticator = oktaAuthenticator;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    public Token authenticate(@HeaderParam("client_id") String client_id,
                              @HeaderParam("client_secret") String client_secret,
                              @HeaderParam("username") String username,
                              @HeaderParam("password") String password,
                              @HeaderParam("grant_type") String grant_type,
                              @HeaderParam("code") String code){

        //TODO: Scope (List of authorizations needed) is not supported yet

        if (grant_type == null) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        if (grant_type.equals(CLIENT_CREDENTIALS)) {
            Client client = validateCredentials(client_id, client_secret, CLIENT_CREDENTIALS);
            return generateToken(client, CLIENT_CREDENTIALS,null);
        } else if (grant_type.equals(SESSION_KEY)) {
            if (code == null) {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }

            User user = ptuiAuthenticator.authenticate(code);
            Client client = validateCredentials(client_id, null, SESSION_KEY);
            return generateToken(client, SESSION_KEY, getUserJson(user));
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    public Token authenticate(AuthRequest authRequest) {
        if (authRequest.getGrantType() == null || (!authRequest.getGrantType().equals(PASSWORD))) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        if (authRequest.getGrantType().equals(PASSWORD)) {
            if (Strings.isNullOrEmpty(authRequest.getUsername()) || Strings.isNullOrEmpty(authRequest.getPassword())) {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }

            User user = oktaAuthenticator.loginUser(authRequest.getUsername(), authRequest.getPassword());
            Client client = validateCredentials(authRequest.getClientId(), authRequest.getClientSecret(), PASSWORD);
            return generateToken(client, PASSWORD, getUserJson(user));
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Timed
    @Path("/token")
    public Token exchangeOktaSessionTokenForNetworkToken(@QueryParam("client_id") String clientId,
                                              @QueryParam("sessionToken") String sessionToken,
                                              @QueryParam("redirectUrl") String redirectUrl) {
        User user = oktaAuthenticator.validateSessionToken(sessionToken);
        Client client = validateCredentials(clientId, null, SESSION_KEY);
        return generateToken(client, PASSWORD, getUserJson(user));
    }

    @GET
    @Timed
    @Path("/validate")
    public Token validateToken(@HeaderParam("access_token") String access_token) {
        Token token = getToken(access_token);
        token.setTokenLastAccessUtc(new Date());
        token.setTokenType(TOKEN_TYPE_BEARER);
        tokenDao.updateToken(token);
        return token;
    }

    @GET
    @Timed
    @Path("/sso")
    public String sso(@HeaderParam("referer") String origin, @HeaderParam("Authorization") String authorization, @QueryParam("partner") String partner) {
        if (Strings.isNullOrEmpty(partner)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        try {
            if (!Strings.isNullOrEmpty(authorization)) {
                Token token = validateToken(authorization.substring(7));
                Client client = clientDao.getClient(partner);
                if (null != client && client.getStatus().equals("Active")) {
                    Token oneTimeToken = generateToken(client, SESSION_KEY, token.getUserDetails());
                    return "{\"partnerUrl\": \"" + odexRedirectURL + "?authcode=" + oneTimeToken.getAccessToken() + "\"}";
                } else {
                    throw new WebApplicationException(Response.Status.UNAUTHORIZED);
                }
            } else {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        } catch (StringIndexOutOfBoundsException se) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

    }

    @GET
    @Timed
    @Path("/validate-user")
    public User validateUser(@HeaderParam("Authorization") String authorization) {
        try {
            if (!Strings.isNullOrEmpty(authorization)) {
                String access_token = authorization.substring(7);
                Token token = tokenDao.getToken(access_token);

                if (token.getUserDetails() != null) {
                    User user = new ObjectMapper().readValue(token.getUserDetails(), User.class);

                    if (token.getTokenExpiryType().equals(ONE_TIME_USE)) {
                        token.setTokenTtl(0);
                        tokenDao.updateToken(token);
                    }

                    if ("odex".equals(token.getClientId())) {
                        return mapOdexUserResponse(user);
                    } else {
                        return user;
                    }
                } else {
                    throw new WebApplicationException(Response.Status.NO_CONTENT);
                }
            } else {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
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

    private Token getToken(@HeaderParam("access_token") String access_token) {
        if (Strings.isNullOrEmpty(access_token)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        Token token = tokenDao.getToken(access_token);

        if (null == token) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else if (checkTTLExpiry(token)) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        return token;
    }

    private Token generateToken(Client client, String grantType, String userDetailsJSON) {
        Token token = Token.builder().clientId(client.getClientId()).grantType(grantType)
              .tokenExpiryType(client.getTokenExpiryType()).tokenTtl(client.getTokenTtl()).tokenType(TOKEN_TYPE_BEARER)
              .accessToken(generateRandomNumberToken(client.getClientId())).tokenGeneratedUtc(new Date())
              .tokenLastAccessUtc(new Date()).userDetails(userDetailsJSON).build();
        Token savedToken = tokenDao.addToken(token);
        savedToken.setTokenType(TOKEN_TYPE_BEARER);
        return savedToken;
    }

    private String generateRandomNumberToken(String clientId) {
        long longToken = Math.abs( random.nextLong() );
        String random = Long.toString( longToken, 16 );
        return ( clientId + ":" + random );
    }

    private Client validateCredentials(String clientId, String clientSecret, String grantType) {
        Client client = clientDao.getClient(clientId);

        if (null == client) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else if ((grantType.equals(CLIENT_CREDENTIALS) || grantType.equals(PASSWORD))
              && (!Strings.isNullOrEmpty(client.getClientSecret()))
              && !client.getClientSecret().equals(clientSecret)) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else {
            return client;
        }
    }

    private boolean checkTTLExpiry(Token token) {
        if (token.getTokenExpiryType().equals(INACTIVITY_TIMEOUT)) {
            return new Date().after(addSeconds(token.getTokenLastAccessUtc(), token.getTokenTtl()));
        } else if (token.getTokenExpiryType().equals(FIXED_TIMEOUT) || token.getTokenExpiryType().equals(ONE_TIME_USE)) {
            return new Date().after(addSeconds(token.getTokenGeneratedUtc(), token.getTokenTtl()));
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private static Date addSeconds(Date date, Integer seconds) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.SECOND, seconds);
        return cal.getTime();
    }

}
