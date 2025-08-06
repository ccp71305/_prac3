package com.inttra.mercury.webbl.networkservices.networkparticipant;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.model.ParticipantAlias;
import com.inttra.mercury.webbl.networkservices.NetworkServiceClient;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public class NetworkParticipantService {

    private final NetworkServiceClient client;
    private final ServiceDefinition networkParticipantServiceDefinition;
    private final ServiceDefinition networkParticipantAliasServiceDefinition;
    private final String NETWORK_PARTICIPANTS_KEY = "network-participants";
    private final String NETWORK_PARTICIPANTS_ALIAS_KEY = "participants-alias";

    @Inject
    public NetworkParticipantService(@Named(NETWORK_PARTICIPANTS_KEY) final ServiceDefinition networkParticipantServiceDefinition,
                                     @Named(NETWORK_PARTICIPANTS_ALIAS_KEY) final ServiceDefinition networkParticipantAliasServiceDefinition,
                                     final NetworkServiceClient client) {
        this.client = client;
        this.networkParticipantServiceDefinition = networkParticipantServiceDefinition;
        this.networkParticipantAliasServiceDefinition = networkParticipantAliasServiceDefinition;
    }

    public Optional<NetworkParticipant> getNetworkParticipantByCompanyId(String inttraCompanyId) {
        String serviceUri = networkParticipantServiceDefinition.getUri() + "/?inttraCompanyId=" + (inttraCompanyId != null ? inttraCompanyId : "");
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        Optional<List<NetworkParticipant>> networkParticipants = client.get(serviceUri, params, new GenericType<List<NetworkParticipant>>() {
        });
        return networkParticipants.flatMap(participants -> participants.stream().findFirst());

    }

    public Optional<NetworkParticipant> getNetworkParticipantBySCACCode(String scac) {
        String serviceUri = networkParticipantServiceDefinition.getUri() + "/?scacCode=" + (scac != null ? scac : "");
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        Optional<List<NetworkParticipant>> networkParticipants = client.get(serviceUri, params, new GenericType<List<NetworkParticipant>>() {
        });
        return networkParticipants.flatMap(participants -> participants.stream().findFirst());

    }

    public Optional<NetworkParticipant> getNetworkParticipantByAlias(AliasCacheKey key) {
        AtomicReference<Optional<NetworkParticipant>> networkParticipant = new AtomicReference<>(Optional.empty());
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(1);
        params.putSingle("participantId", key.getOwnerId());
        Optional<List<ParticipantAlias>> aliases = client.get(networkParticipantAliasServiceDefinition.getUri() + key.getAlias(), params,
                new GenericType<Optional<List<ParticipantAlias>>>() {
                }).orElse(Optional.of(Collections.emptyList()));

        aliases.flatMap(participantAliases -> participantAliases.stream().filter(ParticipantAlias::isActive).findFirst())
                .ifPresent(participant -> networkParticipant.set(getNetworkParticipantByCompanyId(String.valueOf(participant.getRefInttraCompanyId()))));
        return networkParticipant.get();
    }
}
