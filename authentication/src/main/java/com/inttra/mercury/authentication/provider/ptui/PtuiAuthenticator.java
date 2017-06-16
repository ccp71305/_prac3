package com.inttra.mercury.authentication.provider.ptui;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.authentication.model.User;
import com.inttra.mercury.authentication.ptui.AuthServiceResponse;
import com.inttra.mercury.authentication.ptui.UserInfo;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Singleton
@Slf4j
public class PtuiAuthenticator {

    private Client jerseyClient;

    private final String ptuiAuthenticationUri;

    @Inject
    public PtuiAuthenticator(Client jerseyClient, ApplicationConfiguration applicationConfiguration) {
        this.jerseyClient = jerseyClient;
        this.ptuiAuthenticationUri = applicationConfiguration.getSecurityResources().getPtuiAuthenticationUri();
    }

    public User authenticate(String sessionKey) {
        AuthServiceResponse authServiceResponse = this.sendRequest(sessionKey);
        log.debug("cookie session authServiceResponse: {}", authServiceResponse);
        if (!"SUCCESS".equals(authServiceResponse.getStatus())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        // populate user principal
        return convertFromResponse(authServiceResponse);
    }

    private User convertFromResponse(AuthServiceResponse authServiceResponse) {
        // TODO : enhance this by adding more properties later
        User.UserBuilder builder = User.builder();
        builder.userId(authServiceResponse.getContent().getCurrentUserId());
        UserInfo userInfo = authServiceResponse.getContent().getUserInfo();
        if (userInfo != null) {
            return builder.loginName(userInfo.getLoginName())
                    .firstName(userInfo.getFirstName())
                    .surName(userInfo.getSurName())
                    .companyId(userInfo.getCompanyId())
                    .companyName(userInfo.getCompanyName())
                    .build();
        }
        return builder.build();
    }

    private AuthServiceResponse sendRequest(String sessionKey) {
        Entity requestEntity = Entity.entity(String.format("{\"sessionKey\":\"%s\"}", sessionKey), MediaType.APPLICATION_JSON);
        Invocation.Builder invocationBuilder = jerseyClient.target(ptuiAuthenticationUri).request();
        return invocationBuilder.post(requestEntity, AuthServiceResponse.class);
    }
}
