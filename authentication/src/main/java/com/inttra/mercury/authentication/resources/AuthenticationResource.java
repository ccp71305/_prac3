package com.inttra.mercury.authentication.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.authentication.PtuiAuthenticator;
import com.inttra.mercury.authentication.User;
import com.inttra.mercury.authentication.model.Client;
import com.inttra.mercury.authentication.model.Token;
import com.inttra.mercury.authentication.persistence.ClientDao;
import com.inttra.mercury.authentication.persistence.TokenDao;
import lombok.extern.java.Log;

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
@Path("/authenticate")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class AuthenticationResource {

    private final ClientDao clientDao;
    private final TokenDao tokenDao;
    private final PtuiAuthenticator ptuiAuthenticator;

    protected static SecureRandom random = new SecureRandom();

    @Inject
    public AuthenticationResource(ClientDao clientDao, TokenDao tokenDao, PtuiAuthenticator ptuiAuthenticator) {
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
            return generateToken(client);
        } else if (grant_type.equals("authorization_code")) {
            return validateAuthCode(client_id, code);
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
        } else if (checkTTL(token)) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        // TODO: Better return codes

        token.setTokenLastAccessUtc(new Date());
        token.setTokenType("Bearer");
        tokenDao.updateToken(token);

        return token;
    }

    private Token validateAuthCode(String client_id, String code) {
        User user = ptuiAuthenticator.authenticate(code);
        if (user != null) {
            Client client = validateCredentials(client_id, "", "authorization_code");
            if (null == client) {
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            } else {
                Token token = generateToken(client);
                token.setUserId(user.getUserId());
                return token;
            }
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private boolean checkTTL(Token token) {
        if (token.getTokenExpiryType().equals("InactivityTimeout")) {
            return new Date().after(addSeconds(token.getTokenLastAccessUtc(), token.getTokenTTL()));
        } else if (token.getTokenExpiryType().equals("FixedTimeout")) {
            return new Date().after(addSeconds(token.getTokenGeneratedUtc(), token.getTokenTTL()));
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private Token generateToken(Client client) {
        Token token = Token.builder().clientId(client.getClientId()).grantType("client_credentials")
              .tokenExpiryType(client.getTokenExpiryType()).tokenTTL(client.getTokenTTL()).tokenType("Bearer")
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
        } else if (!client.getClientSecret().equals(clientSecret) && grantType.equals("client_credentials")) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        } else {
            return client;
        }
    }

    private static Date addSeconds(Date date, Integer seconds) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.SECOND, seconds);
        return cal.getTime();
    }

}
