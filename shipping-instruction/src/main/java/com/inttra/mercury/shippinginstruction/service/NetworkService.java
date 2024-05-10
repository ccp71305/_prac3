package com.inttra.mercury.shippinginstruction.service;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.client.ServiceClient;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.shippinginstruction.model.networkparticipant.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Slf4j
public class NetworkService {

    private final ServiceClient client;
    private final String NETWORK_SERVICE_NAME = "network-participants";

    private ServiceDefinition serviceDefinition;

    @Inject
    public NetworkService(@Named(NETWORK_SERVICE_NAME) ServiceDefinition serviceDefinition, ServiceClient serviceClient) {
        this.serviceDefinition = serviceDefinition;
        this.client = serviceClient;
    }

    public Optional<NetworkParticipant> getNetworkParticipant(String scacCode) {
        MultivaluedMap<String,String> paramMap = new MultivaluedHashMap<String,String>();
        paramMap.put("scacCode", Arrays.asList(scacCode));
        List<NetworkParticipant> networkParticipants = client.get(serviceDefinition.getUri(), paramMap, new GenericType<List<NetworkParticipant>>() {
        }).orElse(null);

        return getSingleResult(networkParticipants);
    }

    private Optional<NetworkParticipant> getSingleResult(List<NetworkParticipant> networkParticipants) {
        if (networkParticipants == null || networkParticipants.size() == 0) {
            return Optional.empty();
        } else if (networkParticipants.size() == 1) {
            return Optional.ofNullable(networkParticipants.get(0));
        } else {
            throw new IllegalStateException("Found multiple NetworkParticipant objects");
        }
    }
}
