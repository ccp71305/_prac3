package com.inttra.mercury.booking.networkservices.userservice;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.config.ServiceDefinition;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Optional;

public class UserServiceImpl implements UserService {

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "user-service";

    @Inject
    public UserServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                 final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }


    @ExternalCall
    @Override
    public String getUserCompanyId(String loginName) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.add("loginName", loginName);
        try {
            Optional<String> result = client.get(serviceDefinition.getUri() + "/usercompany", params, String.class);
            return result.orElse("");
        } catch (NotFoundException nfe) {
            return "";
        }
    }
}
