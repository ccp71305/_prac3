package com.inttra.mercury.auth.providers.oauth;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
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
import java.nio.file.attribute.UserPrincipal;
import java.util.Calendar;
import java.util.Date;

/**
 *
 */
@Slf4j
public class OAuthProvider {

    public static final int HTTP_SUCCESS_RETURN_CODE = 200;
    public static final int HTTP_FORBIDDEN_RETURN_CODE = 403;

    private Client jerseyClient;

    private final String oauthTokenValidationUri;
    private final String getUserInfoUri;
    private final String inttraPrincipalURL;

    @Inject
    public OAuthProvider(Client jerseyClient, ApplicationConfiguration applicationConfiguration) {
        this.jerseyClient = jerseyClient;
        this.oauthTokenValidationUri = applicationConfiguration.getSecurityResources().getOauthTokenValidationUri();
        this.getUserInfoUri = applicationConfiguration.getSecurityResources().getUserInfoUri();
        this.inttraPrincipalURL = applicationConfiguration.getSecurityResources().getUserPrincipalUri();
    }

    public Token validateToken(String authToken, String rootPath) {
        if (!Strings.isNullOrEmpty(authToken)) {
            WebTarget webResource = jerseyClient.target(oauthTokenValidationUri);
            Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE)
                    .header("Authorization", authToken).header("rootPath", rootPath);
            Response response = invocationBuilder.get();

            if (response.getStatus() == HTTP_SUCCESS_RETURN_CODE) {
                Token token = response.readEntity(Token.class);
                if (null == token || !isTokenValid(token)) {
                    log.error("Token Validation Failed");
                    throw new WebApplicationException(Response.Status.UNAUTHORIZED);
                } else {
                    return token;
                }
            } else if (response.getStatus() == HTTP_FORBIDDEN_RETURN_CODE) {
                response.close();
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            } else {
                response.close();
                throw new WebApplicationException(Response.Status.UNAUTHORIZED);
            }
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    public User getUserInfo(String accessToken) {
        WebTarget webResource = jerseyClient.target(getUserInfoUri);
        Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE).header("Authorization", accessToken);
        Response response = invocationBuilder.get();

        if (response.getStatus() == HTTP_SUCCESS_RETURN_CODE) {
            return response.readEntity(User.class);
        } else {
            response.close();
            log.error("Load User Exception: " + response.getStatus());
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    public <T extends InttraPrincipal> T getInttraPrincipal(String accessToken, Class<T> clazz, String sudoCompanyId, String sudoModule) {
        WebTarget webResource = jerseyClient.target(inttraPrincipalURL);
        Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE).header("Authorization", accessToken);

        if (!Strings.isNullOrEmpty(sudoCompanyId) && !Strings.isNullOrEmpty(sudoModule)) {
            invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE)
                    .header("Authorization", accessToken)
                    .header("sudoCompanyId", sudoCompanyId)
                    .header("sudoModule", sudoModule);
        }

        Response response = invocationBuilder.get();

        if (response.getStatus() == HTTP_SUCCESS_RETURN_CODE) {
            return response.readEntity(clazz);
        } else {
            response.close();
            log.error("Load User Exception: " + response.getStatus());
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    private boolean isTokenValid(Token token) {
        if (token.getTokenExpiryType().equals("InactivityTimeout")) {
            return new Date().before(addSeconds(token.getTokenLastAccessUtc(), token.getTokenTtl()));
        } else if (token.getTokenExpiryType().equals("FixedTimeout") || token.getTokenExpiryType().equals("OneTimeUse")) {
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
