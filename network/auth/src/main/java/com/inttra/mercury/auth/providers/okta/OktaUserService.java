package com.inttra.mercury.auth.providers.okta;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.okta.sdk.authc.credentials.ClientCredentials;
import com.okta.sdk.authc.credentials.TokenClientCredentials;
import com.okta.sdk.client.Client;
import com.okta.sdk.client.Clients;
import com.okta.sdk.resource.ResourceException;
import com.okta.sdk.resource.user.UserBuilder;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;

@Slf4j
public class OktaUserService {

    public static final String USER_ALREADY_EXISTS_ERROR_MESSAGE = "User Already Exists";
    public static final String INTTRA_COMPANY_ID = "inttraCompanyId";
    private javax.ws.rs.client.Client jerseyClient;
    private String octaUrl;
    private String octaAccessToken;

    @Inject
    public OktaUserService(ApplicationConfiguration applicationConfiguration, javax.ws.rs.client.Client jerseyClient) {
        this.jerseyClient = jerseyClient;
        this.octaUrl = applicationConfiguration.getSecurityResources().getOktaConfig().getOktaUrl();
        this.octaAccessToken = applicationConfiguration.getSecurityResources().getOktaConfig().getOktaAccessToken();
    }

    public void createUser(User user) {
        try {
            ClientCredentials clientCredentials = new TokenClientCredentials(octaAccessToken);
            Client client = Clients.builder().setOrgUrl(octaUrl).setClientCredentials(clientCredentials).build();

            try {
                com.okta.sdk.resource.user.User existingUser = client.getUser(user.getLoginName());
                if (existingUser.getProfile().getLogin().equals(user.getLoginName())) {
                    throw new WebApplicationException(USER_ALREADY_EXISTS_ERROR_MESSAGE, Response.Status.BAD_REQUEST);
                }
            } catch (ResourceException re) {
                log.info("User does not exist", re);
            }

            UserBuilder.instance()
                    .setLogin(user.getLoginName())
                    .setFirstName(user.getFirstName())
                    .setLastName(user.getSurName())
                    .setEmail(user.getEmailAddress())
                    .setSecondEmail(user.getSecondaryEmailAddress())
                    .putProfileProperty(INTTRA_COMPANY_ID, user.getCompanyId())
                    .setActive(Boolean.TRUE)
                    .buildAndCreate(client);
        } catch (ResourceException re) {
            log.error("User Creation Failed", re);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }
}

