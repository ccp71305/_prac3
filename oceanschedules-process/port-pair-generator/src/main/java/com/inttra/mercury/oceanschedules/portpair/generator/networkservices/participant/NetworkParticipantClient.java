package com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantQuery;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * this class calls and manages carrier data retrieved from Participant Service
 */
@Singleton
@Slf4j
public class NetworkParticipantClient {

    private static final String PARTICIPANT_SERVICE_KEY = "network-participants";

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String serviceUrl;

    @Inject
    public NetworkParticipantClient(@Named(PARTICIPANT_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        this.serviceUrl = (serviceDefinition.getUri().trim().endsWith("/"))
                ? serviceDefinition.getUri().trim()
                :  serviceDefinition.getUri().trim() + "/";
    }

    public Optional<NetworkParticipant> getByScacCode(String scacCode) {
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .scacCode(scacCode)
                .build();
        final List<NetworkParticipant> networkParticipants = getNetworkParticipants(query);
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

    @WithLocalCache(cacheName = "PARTICIPANT_BY_QUERY_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 360)
    public List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query) {
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(query.toMap());

        final Optional<List<NetworkParticipant>> participants = client.get(
                serviceDefinition.getUri(),
                null,
                params,
                new GenericType<List<NetworkParticipant>>() {
                });
        return participants.orElse(Collections.emptyList());
    }
}
