package com.inttra.mercury.registration.networkservices.user;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.Response;

@Slf4j
public class UserService {
    private final ServiceClient client;
    private ServiceDefinition serviceDefinition;

    private final String USER_SERVICE_NAME = "user";

    @Inject
    public UserService(@Named(USER_SERVICE_NAME) ServiceDefinition serviceDefinition, ServiceClient serviceClient) {
        this.serviceDefinition = serviceDefinition;
        this.client = serviceClient;
    }

    public User createUser(User userRequest) {
        Response response = client.post(serviceDefinition.getUri() , userRequest, Response.class);
        if(response.getStatus() != Response.Status.OK.getStatusCode()) {
             String errorMessage = response.readEntity(String.class);
            log.error("Error while creating User Response status {}  Response message {} ",response.getStatus(),errorMessage);
            throw new RuntimeException("Error while creating User");
        }
        return response.readEntity(User.class);
    }
}
