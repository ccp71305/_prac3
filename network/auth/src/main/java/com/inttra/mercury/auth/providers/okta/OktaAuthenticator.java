package com.inttra.mercury.auth.providers.okta;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.OktaSession;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.auth.persistence.ClientDao;
import com.inttra.mercury.auth.persistence.TokenDao;
import com.inttra.mercury.auth.providers.ptui.PtuiAuthenticator;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.okta.sdk.authc.credentials.ClientCredentials;
import com.okta.sdk.authc.credentials.TokenClientCredentials;
import com.okta.sdk.client.Client;
import com.okta.sdk.client.ClientBuilder;
import com.okta.sdk.client.Clients;
import com.okta.sdk.resource.user.UserBuilder;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.HeaderParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Slf4j
public class OktaAuthenticator {

    public static final String API_AUTHN = "/api/v1/authn";
    public static final String API_SESSIONS = "/api/v1/sessions";
    private javax.ws.rs.client.Client jerseyClient;
    private String octaUrl;
    private String octaAccessToken;

    @Inject
    public OktaAuthenticator(ApplicationConfiguration applicationConfiguration, javax.ws.rs.client.Client jerseyClient) {
        this.jerseyClient = jerseyClient;
        this.octaUrl = applicationConfiguration.getSecurityResources().getOktaConfig().getOktaUrl();
        this.octaAccessToken = applicationConfiguration.getSecurityResources().getOktaConfig().getOktaAccessToken();
    }

    public User loginUser(@HeaderParam("username") String userId, @HeaderParam("password") String password) {
        String authRequest = "{\"username\": \"" + userId + "\", \"password\": \"" + password + "\"}";
        Response response = getResponse(authRequest, octaUrl + API_AUTHN);

        if (response.getStatus() == 200) {
            return buildUserFromOktaSession(response);
        } else {
            response.close();
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    public User validateSessionToken(String sessionToken) {
        String validateOktaSessionTokenRequest = "{\"sessionToken\": \"" + sessionToken + "\"}";
        Response response = getResponse(validateOktaSessionTokenRequest, octaUrl + API_SESSIONS);

        if (response.getStatus() == 200) {
            return getUserFromOkta(response.readEntity(OktaSession.class));
        } else {
            response.close();
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private User getUserFromOkta(OktaSession oktaSession) {
        ClientCredentials clientCredentials = new TokenClientCredentials(octaAccessToken);
        Client client = Clients.builder().setOrgUrl(octaUrl).setClientCredentials(clientCredentials).build();

        com.okta.sdk.resource.user.User oktaUser = client.getUser(oktaSession.getUserId());

        User user = User.builder().firstName(oktaUser.getProfile().getFirstName())
              .surName(oktaUser.getProfile().getLastName())
              .sessionId(oktaSession.getSessionToken()).build();
        return user;
    }

    private Response getResponse(String request, String url) {
        WebTarget webResource = jerseyClient.target(url);
        Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE);
        return invocationBuilder.post(Entity.json(request));
    }

    private User buildUserFromOktaSession(Response response) {
        OktaSession oktaSession = response.readEntity(OktaSession.class);
        log.info(oktaSession.toString());
        User user = User.builder().firstName(oktaSession.get_embedded().getUser().getProfile().getFirstName())
              .surName(oktaSession.get_embedded().getUser().getProfile().getLastName())
              .sessionId(oktaSession.getSessionToken()).build();
        return user;
    }

}
