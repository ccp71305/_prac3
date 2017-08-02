package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.OktaSession;
import com.inttra.mercury.auth.persistence.ClientDao;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.auth.providers.ptui.PtuiAuthenticator;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.OKTAConfig;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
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
    public static final String TOKEN_TYPE_BEARER = "Bearer";
    public static final String INACTIVITY_TIMEOUT = "InactivityTimeout";
    public static final String FIXED_TIMEOUT = "FixedTimeout";
    public static final String ONE_TIME_USE = "OneTimeUse";

    private final URI odexRedirectURL;
    private final ClientDao clientDao;
    private final TokenDao tokenDao;
    private final PtuiAuthenticator ptuiAuthenticator;

    private javax.ws.rs.client.Client jerseyClient;
    private String octaUrl;

    protected static SecureRandom random = new SecureRandom();

    @Inject
    public AuthResource(ApplicationConfiguration applicationConfiguration, ClientDao clientDao, TokenDao tokenDao, PtuiAuthenticator ptuiAuthenticator, javax.ws.rs.client.Client jerseyClient) {
        this.clientDao = clientDao;
        this.tokenDao = tokenDao;
        this.ptuiAuthenticator = ptuiAuthenticator;
        this.odexRedirectURL = UriBuilder.fromUri(applicationConfiguration.getPartnerDetails().getPartnerURL()).build();
        this.jerseyClient = jerseyClient;
        this.octaUrl = applicationConfiguration.getSecurityResources().getOktaConfig().getOktaUrl();
    }

    public User login(@HeaderParam("username") String userId,
                      @HeaderParam("password") String password){

        String request = "{\"username\": \"" + userId + "\", \"password\": \"" + password + "\"}";
        WebTarget webResource = jerseyClient.target(octaUrl + "/api/v1/authn");

        Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE);
        Response response = invocationBuilder.post(Entity.json(request));

        if (response.getStatus() == 200) {
            OktaSession oktaSession = response.readEntity(OktaSession.class);
            User user = User.builder().firstName(oktaSession.get_embedded().getUser().getProfile().getFirstName())
                  .surName(oktaSession.get_embedded().getUser().getProfile().getLastName())
                  .sessionId(oktaSession.getSessionToken()).build();
            return user;
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    public Token authenticate(@HeaderParam("client_id") String client_id,
                              @HeaderParam("client_secret") String client_secret,
                              @HeaderParam("grant_type") String grant_type,
                              @HeaderParam("code") String code){

        //TODO: Scope (List of authorizations needed) is not supported yet

        if (grant_type.equals(CLIENT_CREDENTIALS)) {
            Client client = validateCredentials(client_id, client_secret, CLIENT_CREDENTIALS);
            Token token = generateToken(client, CLIENT_CREDENTIALS,null);
            token.setTokenType(TOKEN_TYPE_BEARER);
            return token;
        } else if (grant_type.equals(SESSION_KEY)) {

            /*
             * Note: Creating a new Extension Grant Type Session_Key -> to be retired for password grant when implementing SSO
             */

            User user = ptuiAuthenticator.authenticate(code);
            Client client = validateCredentials(client_id, null, SESSION_KEY);
            final ObjectMapper mapper = new ObjectMapper();
            String userJson;
            try {
                userJson = mapper.writeValueAsString(user);
            } catch (JsonProcessingException e) {
                throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
            }
            Token token = generateToken(client, SESSION_KEY, userJson);
            token.setTokenType(TOKEN_TYPE_BEARER);
            return token;
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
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
    public void sso(@HeaderParam("Authorization") String authorization, @QueryParam("partner") String partner) {
        if (Strings.isNullOrEmpty(partner)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        try {
            if (!Strings.isNullOrEmpty(authorization)) {
                Token token = validateToken(authorization.substring(7));
                Client client = clientDao.getClient(partner);
                if (null != client && client.getStatus().equals("Active")) {
                    Token oneTimeToken = generateToken(client, SESSION_KEY, token.getUserDetails());
                    oneTimeToken.setTokenType(TOKEN_TYPE_BEARER);
                    Response response = Response.seeOther(UriBuilder.fromUri(odexRedirectURL).build()).build();
                    response.getHeaders().add("Authorization", oneTimeToken.getTokenType() + " " + oneTimeToken.getAccessToken());
                    throw new WebApplicationException(response);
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
                System.out.println("Token User:" + token.getUserDetails());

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

        return tokenDao.addToken(token);
    }

    private String generateRandomNumberToken(String clientId) {
        long longToken = Math.abs( random.nextLong() );
        String random = Long.toString( longToken, 16 );
        return ( clientId + ":" + random );
    }

    //TODO: UserId Handling (When User Domain is introduced)

    private Client validateCredentials(String clientId, String clientSecret, String grantType) {
        Client client = clientDao.getClient(clientId);

        if (null == client) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else if (grantType.equals(CLIENT_CREDENTIALS)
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
