package com.inttra.mercury.authentication.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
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

    protected static SecureRandom random = new SecureRandom();

    @Inject
    public AuthenticationResource(ClientDao clientDao, TokenDao tokenDao) {
        this.clientDao = clientDao;
        this.tokenDao = tokenDao;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    public Token authenticate(@QueryParam("clientId")  String clientId, @QueryParam("clientSecret")  String clientSecret) {
        Client client = validateCredentials(clientId, clientSecret);
        return generateToken(client);
    }

    @GET
    @Timed
    @Path("/validate")
    public Token validateToken(@QueryParam("accessToken")  String accessToken) {

        if (Strings.isNullOrEmpty(accessToken)) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        Token token = tokenDao.getToken(accessToken);

        if (null == token) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        } else if (checkTTL(token)) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

        // TODO: Better return codes

        token.setTokenLastAccessUtc(new Date());
        tokenDao.updateToken(token);

        return token;
    }

    private boolean checkTTL(Token token) {
        if (token.getTokenExpiryType().equals("InactivityTimeout")) {
            return new Date().after(addSeconds(token.getTokenLastAccessUtc(), token.getTokenTTL()));
        } else if (token.getTokenExpiryType().equals("FixedTimeout")) {
            return new Date().after(addSeconds(token.getTokenGeneratedUtc(), token.getTokenTTL()));
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    private Token generateToken(Client client) {
        Token token = Token.builder().clientId(client.getClientId()).grantType("client_credentials")
              .tokenExpiryType(client.getTokenExpiryType()).tokenTTL(client.getTokenTTL())
              .accessToken(generateToken(client.getClientId())).tokenGeneratedUtc(new Date())
              .tokenLastAccessUtc(new Date()).build();

        return tokenDao.addToken(token);
    }

    private synchronized String generateToken( String clientId ) {
        long longToken = Math.abs( random.nextLong() );
        String random = Long.toString( longToken, 16 );
        return ( clientId + ":" + random );
    }

    //TODO: UserId Handling (When User Domain is introduced)

    private Client validateCredentials(@QueryParam("clientId") String clientId, @QueryParam("clientSecret") String clientSecret) {
        Client client = clientDao.getClient(clientId);

        if (null == client) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        } else if (!client.getClientSecret().equals(clientSecret)) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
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
