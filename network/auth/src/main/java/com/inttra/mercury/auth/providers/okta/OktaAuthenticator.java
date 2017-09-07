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
import com.okta.sdk.client.Clients;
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
        String request = "{\"username\": \"" + userId + "\", \"password\": \"" + password + "\"}";
        WebTarget webResource = jerseyClient.target(octaUrl + "/api/v1/authn");

        Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE);
        Response response = invocationBuilder.post(Entity.json(request));

        if (response.getStatus() == 200) {
            OktaSession oktaSession = response.readEntity(OktaSession.class);
            log.info(oktaSession.toString());
            User user = User.builder().firstName(oktaSession.get_embedded().getUser().getProfile().getFirstName())
                  .surName(oktaSession.get_embedded().getUser().getProfile().getLastName())
                  .sessionId(oktaSession.getSessionToken()).build();
            return user;
        } else {
            response.close();
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }
}
