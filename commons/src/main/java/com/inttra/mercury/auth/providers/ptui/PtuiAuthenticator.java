package com.inttra.mercury.auth.providers.ptui;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Address;
import com.inttra.mercury.auth.providers.ptui.model.CompanyAddress;
import com.inttra.mercury.auth.providers.ptui.model.ResponseContent;
import com.inttra.mercury.auth.providers.ptui.model.UserAccess;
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
import java.util.Arrays;
import java.util.Collections;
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
        ResponseContent authServiceResponse = this.sendRequest(sessionKey);

        if (!"SUCCESS".equalsIgnoreCase(authServiceResponse.getStatus())) {
            log.debug(authServiceResponse.toString());
            throw new WebApplicationException(Response.Status.UNAUTHORIZED);
        }
        User user = mapUserInfo(authServiceResponse);
        user.setEntitlements(new HashSet<>(Arrays.asList("OceanSchedule", "Network")));
        log.debug("User {} {} passed authentication", user.getLoginName(), user.getUserId());

        return user;
    }

    private User mapUserInfo(ResponseContent authServiceResponse) {
        // TODO : enhance this by adding more properties later
        UserDetails userDetails = null;
        UserAccess userAccess = null;
        if (authServiceResponse.getContent() != null) {
            userDetails = authServiceResponse.getContent().getUserInfo();
            userAccess = authServiceResponse.getContent().getUserAccess();
        } else if (authServiceResponse.getUserDetails() != null) {
            userDetails = authServiceResponse.getUserDetails();
            userAccess = authServiceResponse.getUserDetails().getUserAccess();
        }


        Set<String> roles = null;
        if (userAccess != null) {
            roles = new HashSet<>(userAccess.getUserRoles());
            roles.add("NETWORK_USER");
            roles.add("OCEANSCHEDULE_USER");
        }

        if (userDetails != null) {
            Address address = null;
            if (null != userDetails.getCompanyAddress()) {
                CompanyAddress companyAddress = userDetails.getCompanyAddress();
                address = Address.builder().street1(companyAddress.getAddressLine1())
                        .street2(companyAddress.getAddressLine2())
                        .street3(companyAddress.getAddressLine3())
                        .city(companyAddress.getCityName())
                        .state(companyAddress.getStateName())
                        .country(companyAddress.getCountryName())
                        .zip(companyAddress.getPostalCode())
                        .build();
            }

            return User.builder()
                  .userId(userDetails.getUserId())
                  .loginName(userDetails.getLoginName())
                  .firstName(userDetails.getFirstName())
                  .surName(userDetails.getSurName())
                  .companyId(userDetails.getCompanyId())
                  .companyName(userDetails.getCompanyName())
                  .emailAddress(userDetails.getEmailAddress())
                  .primaryPhone(userDetails.getPrimaryPhone())
                  .address(address)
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
