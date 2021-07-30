package com.inttra.mercury.visibility.common.networkservices.participant;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class NetworkParticipantServiceImpl implements NetworkParticipantService {

    private static final String NETWORK_SERVICE_KEY = "network-participants";

    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String serviceUrl;

    @Inject
    public NetworkParticipantServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        this.serviceUrl = (serviceDefinition.getUri().trim().endsWith("/"))
                ? serviceDefinition.getUri().trim()
                :  serviceDefinition.getUri().trim() + "/";
    }

    @Override
    @WithLocalCache(cacheName = "PARTICIPANT_BY_QUERY_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query) {
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(query.toMap());
        try {
            final Optional<List<NetworkParticipant>> participants = client.get(
                    serviceDefinition.getUri(),
                    params,
                    new GenericType<List<NetworkParticipant>>() {
                    });
            return participants.orElse(Collections.emptyList());
        } catch (BadRequestException badRequest) {
            return Collections.emptyList();
        }
    }

    /**
     * No cache annotation needed since already cached by calling getNetworkParticipants(NetworkParticipantQuery query)
     */
    @Override
    public Optional<NetworkParticipant> getByInttraCompanyId(String inttraCompanyId) {
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .inttraCompanyId(inttraCompanyId)
                .build();
        final List<NetworkParticipant> networkParticipants = getNetworkParticipants(query);
        return getSingleResult(networkParticipants);
    }

    @Override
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

    @Override
    public Optional<NetworkParticipant> getByGlobalId(String globalId) {
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .globalId(globalId)
                .build();
        final List<NetworkParticipant> networkParticipants = getNetworkParticipants(query);
        return getSingleResult(networkParticipants);
    }

    @Override
    @WithLocalCache(cacheName = "PARTICIPANT_BY_ID_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 30, enableMetrics = true)
    public Optional<NetworkParticipant> getById(int id) {
        String url = serviceUrl + id;
        try {
            return client.get(url, null, NetworkParticipant.class);
        } catch (BadRequestException badRequest) {
            return Optional.empty();
        }
    }
}
