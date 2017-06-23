package com.inttra.mercury.authentication;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.authentication.ptui.ResponseContent;
import com.inttra.mercury.authentication.ptui.UserDetails;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
        ResponseContent authServiceResponse = this.sendRequest(sessionKey);
        log.debug("cookie session authServiceResponse: {}", authServiceResponse);
        if (!"Success".equals(authServiceResponse.getStatus())) {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }

        User user = convertFromResponse(authServiceResponse);
        log.debug("User {} {} passed authentication", user.getLoginName(), user.getUserId());
        // populate user principal
        return user;
    }

    private User convertFromResponse(ResponseContent authServiceResponse) {
        // TODO : enhance this by adding more properties later
        User.UserBuilder builder = User.builder();
        builder.userId(authServiceResponse.getUserDetails().getUserId());
        UserDetails userDetails = authServiceResponse.getUserDetails();
        Set<String> roles = null;
        if (userDetails.getUserAccess() != null) {
            roles = new HashSet<>(userDetails.getUserAccess().getUserRoles());
        }
        if (userDetails != null) {
            return builder.loginName(userDetails.getLoginName())
                    .firstName(userDetails.getFirstName())
                    .surName(userDetails.getSurName())
                    .companyId(userDetails.getCompanyId())
                    .companyName(userDetails.getCompanyName())
                    .emailAddress(userDetails.getEmailAddress())
                    .primaryPhone(userDetails.getPrimaryPhone())
                    .roles(roles)
                    .build();
        }
        return builder.build();
    }

    private ResponseContent sendRequest(String sessionKey) {
        Entity requestEntity = Entity.entity(String.format("{\"sessionKey\":\"%s\"}", sessionKey), MediaType.APPLICATION_JSON);
        Invocation.Builder invocationBuilder = jerseyClient.target(ptuiAuthenticationUri).request();
        return invocationBuilder.post(requestEntity, ResponseContent.class);
    }
}
