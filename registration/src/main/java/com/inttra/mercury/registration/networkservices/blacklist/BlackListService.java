package com.inttra.mercury.registration.networkservices.blacklist;

import com.google.inject.Inject;
import jakarta.ws.rs.core.Response;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.registration.networkservices.company.model.EmailBlacklist;
import com.inttra.mercury.registration.model.ExceptionResponse;
import jakarta.inject.Named;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BlackListService {
    private final ServiceClient client;
    private ServiceDefinition serviceDefinition;

    @Inject
    public BlackListService(@Named("blacklist") ServiceDefinition serviceDefinition, ServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    public boolean isEmailBlackListed(String email) {
        Response response = client.post(serviceDefinition.getUri(), email, Response.class);
        if (response.getStatus() == Response.Status.OK.getStatusCode()) {
            EmailBlacklist emailBlacklist = response.readEntity(EmailBlacklist.class);
            return emailBlacklist != null &&
                emailBlacklist.getEmailAddress() != null &&
                !emailBlacklist.getEmailAddress().isEmpty();
        }
        else if (response.getStatus() == Response.Status.NOT_FOUND.getStatusCode()) {
            return false;
        }
        else {
            ExceptionResponse errorResponse = response.readEntity(ExceptionResponse.class);
            log.error("Error While checking for Blacklist Email . Response status {} Response message {} ",
                response.getStatus(), errorResponse.getErrorMessages());
            throw new RuntimeException(String.join(",", errorResponse.getErrorMessages()));
        }
    }
}
