package com.inttra.mercury.webbl.networkservices.networkparticipant;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.networkservices.NetworkServiceClient;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;

import java.util.List;
import java.util.Optional;

public class NetworkParticipantService {

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_PARTICIPANTS_KEY = "network-participants";

    @Inject
    public NetworkParticipantService(@Named(NETWORK_PARTICIPANTS_KEY) final ServiceDefinition serviceDefinition,
                                     final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    public Optional<NetworkParticipant> getNetworkParticipanByCompanyId(String inttraCompanyId) {
        String serviceUri = serviceDefinition.getUri() + "/?inttraCompanyId=" + (inttraCompanyId != null ? inttraCompanyId : "");
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        Optional<List<NetworkParticipant>> networkParticipants = client.get(serviceUri, params, new GenericType<List<NetworkParticipant>>() {
        });
        return networkParticipants.flatMap(participants -> participants.stream().findFirst());

    }

    public Optional<NetworkParticipant> getNetworkParticipanBySCACCode(String scac) {
        String serviceUri = serviceDefinition.getUri() + "/?scacCode=" + (scac != null ? scac : "");
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        Optional<List<NetworkParticipant>> networkParticipants = client.get(serviceUri, params, new GenericType<List<NetworkParticipant>>() {
        });
        return networkParticipants.flatMap(participants -> participants.stream().findFirst());

    }
}
