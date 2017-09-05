package com.inttra.mercury.auth.providers.oauth;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.auth.model.User;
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
    private final String getUserInfoUri;

    @Inject
    public OAuthProvider(Client jerseyClient, ApplicationConfiguration applicationConfiguration) {
        this.jerseyClient = jerseyClient;
        this.oauthTokenValidationUri = applicationConfiguration.getSecurityResources().getOauthTokenValidationUri();
        this.getUserInfoUri = applicationConfiguration.getSecurityResources().getUserInfoUri();
    }

    public boolean isTokenValid(Token token) {
        if (token.getTokenExpiryType().equals("InactivityTimeout")) {
            return new Date().before(addSeconds(token.getTokenLastAccessUtc(), token.getTokenTtl()));
        } else if (token.getTokenExpiryType().equals("FixedTimeout") || token.getTokenExpiryType().equals("OneTimeUse")) {
            return new Date().before(addSeconds(token.getTokenGeneratedUtc(), token.getTokenTtl()));
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    public Token getToken(String access_token) {
        WebTarget webResource = jerseyClient.target(oauthTokenValidationUri);
        Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE).header("access_token", access_token);
        Response response = invocationBuilder.get();

        if (response.getStatus() == HTTP_SUCCESS_RETURN_CODE) {
            Token token = response.readEntity(Token.class);
            return token;
        } else {
            response.close();
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    public User getUserInfo(String accessToken) {
        WebTarget webResource = jerseyClient.target(getUserInfoUri);
        Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE).header("Authorization", accessToken);
        Response response = invocationBuilder.get();

        if (response.getStatus() == HTTP_SUCCESS_RETURN_CODE) {
            User user = response.readEntity(User.class);
            return user;
        } else {
            response.close();
            log.error("Load User Exception: " + response.getStatus());
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    private static Date addSeconds(Date date, Integer seconds) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.SECOND, seconds);
        return cal.getTime();
    }
}
