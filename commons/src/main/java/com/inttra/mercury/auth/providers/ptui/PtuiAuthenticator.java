package com.inttra.mercury.auth.providers.ptui;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.providers.ptui.model.ResponseContent;
import com.inttra.mercury.auth.providers.ptui.model.UserDetails;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashSet;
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
        //ResponseContent authServiceResponse = this.sendRequest(sessionKey);

        // TODO : remove ptui auth
//        if (!"Success".equals(authServiceResponse.getStatus())) {
//            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
//        }
//        User user = mapUserInfo(authServiceResponse);
        User user = User.builder().userId(802287)
                .firstName("FirstNameMocked")
                .surName("LastNameMocked")
                .loginName("CU2000")
                .build();
        log.debug("User {} {} passed authentication", user.getLoginName(), user.getUserId());

        return user;
    }

    private User mapUserInfo(ResponseContent authServiceResponse) {
        // TODO : enhance this by adding more properties later
        UserDetails userDetails = authServiceResponse.getUserDetails();

        if (userDetails != null) {
            Set<String> roles = null;
            if (userDetails.getUserAccess() != null) {
                roles = new HashSet<>(userDetails.getUserAccess().getUserRoles());
            }

            return User.builder()
                  .userId(authServiceResponse.getUserDetails().getUserId())
                  .loginName(userDetails.getLoginName())
                  .firstName(userDetails.getFirstName())
                  .surName(userDetails.getSurName())
                  .companyId(userDetails.getCompanyId())
                  .companyName(userDetails.getCompanyName())
                  .emailAddress(userDetails.getEmailAddress())
                  .primaryPhone(userDetails.getPrimaryPhone())
                  .roles(roles)
                  .build();
        } else {
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
    }

    private ResponseContent sendRequest(String sessionKey) {
        Entity requestEntity = Entity.entity(String.format("{\"sessionKey\":\"%s\"}", sessionKey), MediaType.APPLICATION_JSON);
        Invocation.Builder invocationBuilder = jerseyClient.target(ptuiAuthenticationUri).request();
        Response response = invocationBuilder.post(requestEntity);
        return response.readEntity(ResponseContent.class);
    }
}
