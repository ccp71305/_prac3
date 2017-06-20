package com.inttra.mercury.authentication;

import com.google.inject.Inject;
import com.inttra.mercury.config.ApplicationConfiguration;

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
public class OAuthProvider {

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

        if (Response.Status.OK.equals(response.getStatus())) {
            return response.readEntity(Token.class);
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private boolean checkTTL(Token token) {
        if (token.getToken_expiry_type().equals("InactivityTimeout")) {
            return new Date().after(addSeconds(token.getToken_last_access_utc(), token.getToken_ttl()));
        } else if (token.getToken_expiry_type().equals("FixedTimeout")) {
            return new Date().after(addSeconds(token.getToken_generated_utc(), token.getToken_ttl()));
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
