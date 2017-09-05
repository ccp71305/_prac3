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

    public User getOktaUser(@HeaderParam("code") String code) {
        User user;
        WebTarget webResource = jerseyClient.target(octaUrl + "/api/v1/sessions/" + code);
        Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE);
        Response response = invocationBuilder.get();
        String Session = response.readEntity(String.class);
        log.info(Session);

        //TODO: Session Key generated through primary login method is not working as expected - need to debug...

        if (response.getStatus() == 200) {
            String userEmail = ""; //Need to get from validated user session (Session object declared above)

            // No need to define anything else; build the Client instance. The ClientCredential information will be automatically found
            // in pre-defined locations.
            ClientCredentials clientCredentials = new TokenClientCredentials(octaAccessToken);
            com.okta.sdk.client.Client oktaClient = Clients.builder().setOrgUrl(octaUrl).setClientCredentials(clientCredentials).build();

            com.okta.sdk.resource.user.User oktaUser = oktaClient.getUser(userEmail);

            //TODO: Need to add more parameters as requred in to user object from okta user object
            user = User.builder().firstName(oktaUser.getProfile().getFirstName())
                  .surName(oktaUser.getProfile().getLastName()).build();
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        return user;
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
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }
}
