package com.inttra.mercury.registration.networkservices.networkparticipant;

import com.google.inject.Inject;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.Response;
import jakarta.inject.Named;

import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Slf4j
public class NetworkParticipantService {
    private final ServiceClient client;
    private ServiceDefinition serviceDefinition;

    @Inject
    public NetworkParticipantService(@Named("network-participants") ServiceDefinition serviceDefinition, ServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    public boolean checkIfScacCodeExists(String scacCode) {
        String url = serviceDefinition.getUri() + "?scacCode=" + scacCode + "&includeInactive=false";
        Optional<Response> response = client.get(url, null, Response.class);
        if (response.isPresent() && response.get().getStatus() == Response.Status.OK.getStatusCode()) {
            List<?> participants = response.get().readEntity(List.class);
            response.get().close();
            // Return true if participants found (SCAC exists), false otherwise
            return participants != null && !participants.isEmpty();
        }
        response.ifPresent(Response::close);
        // - The response is not present (API call failed)
        // - The response status is not 200 OK
        // In both cases, we assume the SCAC code does not exist.
        return false;
    }
}