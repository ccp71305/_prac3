package com.inttra.mercury.users.providers.okta;

import com.google.common.base.Strings;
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
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Slf4j
public class OktaUserService {

    public static final String USER_ALREADY_EXISTS_ERROR_MESSAGE = "User Already Exists";
    public static final String MISSING_USER_ERROR_MESSAGE = "Invalid User Login Name";
    public static final String INTTRA_COMPANY_ID = "inttraCompanyId";
    private final String apiUsersResetPwdUrl;
    private final String apiUsersUnlockUrl;
    private final String apiUsersChangePwdUrl;
    private final String apiUsersSetPwdUrl;
    private final String apiUsersSuspendUrl;
    private final String apiUsersUnsuspendUrl;
    private final String apiUsersActivateUrl;

    private javax.ws.rs.client.Client jerseyClient;
    private String octaUrl;
    private String octaAccessToken;

    @Inject
    public OktaUserService(ApplicationConfiguration applicationConfiguration, javax.ws.rs.client.Client jerseyClient) {
        this.jerseyClient = jerseyClient;
        this.octaUrl = applicationConfiguration.getOktaConfig().getOktaUrl();
        this.octaAccessToken = applicationConfiguration.getOktaConfig().getOktaAccessToken();
        this.apiUsersResetPwdUrl = applicationConfiguration.getOktaConfig().getOktaResetPwdURL();
        this.apiUsersUnlockUrl = applicationConfiguration.getOktaConfig().getOktaUnlockUserURL();
        this.apiUsersChangePwdUrl = applicationConfiguration.getOktaConfig().getOktaChangePwdURL();
        this.apiUsersSetPwdUrl = applicationConfiguration.getOktaConfig().getOktaSetPwdURL();
        this.apiUsersSuspendUrl = applicationConfiguration.getOktaConfig().getOktaSuspendUserURL();
        this.apiUsersUnsuspendUrl = applicationConfiguration.getOktaConfig().getOktaUnsuspendUserURL();
        this.apiUsersActivateUrl = applicationConfiguration.getOktaConfig().getOktaActivateUserURL();
    }

    public User getUser(String loginName){
        ClientCredentials clientCredentials = new TokenClientCredentials(octaAccessToken);
        Client client = Clients.builder().setOrgUrl(octaUrl).setClientCredentials(clientCredentials).build();

        try {
            com.okta.sdk.resource.user.User oktaUser = client.getUser(loginName);
            return User.builder().firstName(oktaUser.getProfile().getFirstName())
                    .surName(oktaUser.getProfile().getLastName())
                    .loginName(oktaUser.getProfile().getLogin())
                    .emailAddress(oktaUser.getProfile().getEmail())
                    .lastLogin(oktaUser.getLastLogin())
                    .userStatus(oktaUser.getStatus().toString())
                    .build();
        } catch (ResourceException | IllegalArgumentException e) {
            throw new WebApplicationException(MISSING_USER_ERROR_MESSAGE + ": " + loginName, Response.Status.BAD_REQUEST);
        }
    }

    public void createUser(User user) {
        try {
            ClientCredentials clientCredentials = new TokenClientCredentials(octaAccessToken);
            Client client = Clients.builder().setOrgUrl(octaUrl).setClientCredentials(clientCredentials).build();

            UserBuilder.instance()
                    .setLogin(user.getLoginName())
                    .setPassword(user.getPassword())
                    .setFirstName(user.getFirstName())
                    .setLastName(user.getSurName())
                    .setEmail(user.getEmailAddress())
                    .setSecondEmail(user.getSecondaryEmailAddress())
                    .putProfileProperty(INTTRA_COMPANY_ID, user.getCompanyId())
                    .setActive(Boolean.FALSE)
                    .buildAndCreate(client);

            if (!Strings.isNullOrEmpty(user.getPassword())) {
                System.out.println("Changing Password");
                changePassword(user.getLoginName(), user.getPassword());
            }
        } catch (ResourceException re) {
            log.error("User Creation Failed", re);
            throw new WebApplicationException("Error Message:" + re.getMessage(), Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    public boolean checkUserExists(String loginName) {
        try {
            ClientCredentials clientCredentials = new TokenClientCredentials(octaAccessToken);
            Client client = Clients.builder().setOrgUrl(octaUrl).setClientCredentials(clientCredentials).build();
            com.okta.sdk.resource.user.User existingUser = client.getUser(loginName);
            if (existingUser.getProfile().getLogin().equals(loginName)) {
                return true;
            }
        } catch (ResourceException re) {
            log.info("User does not exist", re);
        }
        return false;
    }

    public void activateUser(String loginName, String password) {
        String url = octaUrl + apiUsersActivateUrl.replace("loginName", loginName);
        executeRequest(url, null, true);
        changePassword(loginName, password);
    }

    public void activateUser(String loginName) {
        String url = octaUrl + apiUsersActivateUrl.replace("loginName", loginName);
        executeRequest(url, null, true);
    }

    public void resetPassword(String loginName) {
        String url = octaUrl + apiUsersResetPwdUrl.replace("loginName", loginName);
        executeRequest(url, null, true);
    }

    public void suspendUser(String loginName) {
        String url = octaUrl + apiUsersSuspendUrl.replace("loginName", loginName);
        executeRequest(url, null, true);
    }

    public void unsuspendUser(String loginName) {
        String url = octaUrl + apiUsersUnsuspendUrl.replace("loginName", loginName);
        executeRequest(url, null, true);
    }

    public void unlockUser(String loginName) {
        String url = octaUrl + apiUsersUnlockUrl.replace("loginName", loginName);
        String body = "{\"username\": \"" + loginName + "\", \"factorType\": \"EMAIL\"}";
        executeRequest(url, body, false);
    }

    public void changePassword(String loginName, String oldPassword, String newPassword) {
        String url = octaUrl + apiUsersChangePwdUrl.replace("loginName", loginName);
        String body = "{\"oldPassword\": { \"value\": \"" + oldPassword + "\" },\"newPassword\": { \"value\": \"" + newPassword + "\" }}";
        executeRequest(url, body, true);
    }

    public void changePassword(String loginName, String newPassword) {
        String url = octaUrl + apiUsersSetPwdUrl.replace("loginName", loginName);
        String body = "{\"credentials\": {\"password\" : { \"value\": \"" + newPassword + "\" }}}";
        executeRequest(url, body, true);
    }

    private void executeRequest(String url, String body, boolean includeAuthToken) {
        WebTarget webResource = jerseyClient.target(url);
        Invocation.Builder invocationBuilder = webResource.request(MediaType.APPLICATION_JSON_TYPE);
        if (includeAuthToken) {
            invocationBuilder.header("Authorization", "SSWS " + octaAccessToken);
        }
        Response response = invocationBuilder.post(Entity.json(body));

        if (response.getStatus() == 200) {
            response.close();
        } else {
            int status = response.getStatus();
            response.close();
            throw new WebApplicationException(Response.Status.fromStatusCode(status));
        }
    }

}

