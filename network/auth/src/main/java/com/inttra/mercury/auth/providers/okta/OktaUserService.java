package com.inttra.mercury.auth.providers.okta;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.okta.sdk.authc.credentials.ClientCredentials;
import com.okta.sdk.authc.credentials.TokenClientCredentials;
import com.okta.sdk.client.Client;
import com.okta.sdk.client.Clients;
import com.okta.sdk.resource.user.UserBuilder;

public class OktaUserService {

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

    public User createUser(User user) {
        ClientCredentials clientCredentials = new TokenClientCredentials(octaAccessToken);
        Client client = Clients.builder().setOrgUrl(octaUrl).setClientCredentials(clientCredentials).build();
        com.okta.sdk.resource.user.User oktaUser =
                UserBuilder.instance()
                        .setLogin(user.getLoginName())
                        .setFirstName(user.getFirstName())
                        .setLastName(user.getSurName())
                        .setEmail(user.getEmailAddress())
                        .setSecondEmail(user.getSecondaryEmailAddress())
                        .putProfileProperty(INTTRA_COMPANY_ID, user.getCompanyId())
                        .setActive(Boolean.TRUE)
                        .buildAndCreate(client);

        return user;
    }
}

