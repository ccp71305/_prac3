package com.inttra.mercury.authentication;

import com.google.inject.Inject;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Calendar;
import java.util.Date;

/**
 *
 */
@Slf4j
public class OAuthProvider {

    public static final int HTTP_SUCCESS_RETURN_CODE = 200;
    private Client jerseyClient;

    private final String oauthTokenValidationUri;

    @Inject
    public OAuthProvider(Client jerseyClient, ApplicationConfiguration applicationConfiguration) {
        this.jerseyClient = jerseyClient;
        this.oauthTokenValidationUri = applicationConfiguration.getSecurityResources().getOauthTokenValidationUri();
    }


    public boolean validateToken(String access_token) {
        return checkTTL(getToken(access_token));
    }

    private Token getToken(String access_token) {
        WebTarget webResource = jerseyClient.target(oauthTokenValidationUri);
        Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE).header("access_token", access_token);
        Response response = invocationBuilder.get();

        if (response.getStatus() == HTTP_SUCCESS_RETURN_CODE) {
            Token token = response.readEntity(Token.class);
            return token;
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private boolean checkTTL(Token token) {
        if (token.getTokenExpiryType().equals("InactivityTimeout")) {
            return new Date().before(addSeconds(token.getTokenLastAccessUtc(), token.getTokenTtl()));
        } else if (token.getTokenExpiryType().equals("FixedTimeout")) {
            return new Date().before(addSeconds(token.getTokenGeneratedUtc(), token.getTokenTtl()));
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
