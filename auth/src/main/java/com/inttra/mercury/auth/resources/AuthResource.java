package com.inttra.mercury.auth.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Client;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.ClientDao;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.auth.providers.ptui.PtuiAuthenticator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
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

    private final ClientDao clientDao;
    private final TokenDao tokenDao;
    private final PtuiAuthenticator ptuiAuthenticator;

    protected static SecureRandom random = new SecureRandom();

    @Inject
    public AuthResource(ClientDao clientDao, TokenDao tokenDao, PtuiAuthenticator ptuiAuthenticator) {
        this.clientDao = clientDao;
        this.tokenDao = tokenDao;
        this.ptuiAuthenticator = ptuiAuthenticator;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    public Token authenticate(@HeaderParam("client_id")  String client_id,
                              @HeaderParam("client_secret")  String client_secret,
                              @HeaderParam("grant_type") String grant_type,
                              @HeaderParam("code") String code){

        //TODO: Scope (List of authorizations needed) is not supported yet

        if (grant_type.equals("client_credentials")) {
            Client client = validateCredentials(client_id, client_secret, "client_credentials");
            Token token = generateToken(client);
            token.setTokenType("Bearer");
            return token;
        } else if (grant_type.equals("authorization_code")) {
            User user = ptuiAuthenticator.authenticate(code);
            Client client = validateCredentials(client_id, null, "authorization_code");

        } else {
            throw new WebApplicationException(Response.Status.NOT_IMPLEMENTED);
        }
    }

    @GET
    @Timed
    @Path("/validate")
    public Token validateToken(@HeaderParam("access_token")  String access_token) {

        if (Strings.isNullOrEmpty(access_token)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }

        Token token = tokenDao.getToken(access_token);

        if (null == token) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else if (checkTTLExpiry(token)) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        // TODO: Better return codes

        token.setTokenLastAccessUtc(new Date());
        token.setTokenType("Bearer");
        tokenDao.updateToken(token);

        return token;
    }

    private Token generateToken(Client client) {
        Token token = Token.builder().clientId(client.getClientId()).grantType("client_credentials")
              .tokenExpiryType(client.getTokenExpiryType()).tokenTtl(client.getTokenTtl()).tokenType("Bearer")
              .accessToken(generateToken(client.getClientId())).tokenGeneratedUtc(new Date())
              .tokenLastAccessUtc(new Date()).build();

        return tokenDao.addToken(token);
    }

    private String generateToken( String clientId ) {
        long longToken = Math.abs( random.nextLong() );
        String random = Long.toString( longToken, 16 );
        return ( clientId + ":" + random );
    }

    //TODO: UserId Handling (When User Domain is introduced)

    private Client validateCredentials(String clientId, String clientSecret, String grantType) {
        Client client = clientDao.getClient(clientId);

        if (null == client) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else if (grantType.equals("client_credentials")
              && (!Strings.isNullOrEmpty(client.getClientSecret()))
              && !client.getClientSecret().equals(clientSecret)) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else {
            return client;
        }
    }

    private boolean checkTTLExpiry(Token token) {
        if (token.getTokenExpiryType().equals("InactivityTimeout")) {
            return new Date().after(addSeconds(token.getTokenLastAccessUtc(), token.getTokenTtl()));
        } else if (token.getTokenExpiryType().equals("FixedTimeout")) {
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
