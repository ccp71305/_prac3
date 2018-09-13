package com.inttra.mercury.oceanschedules.process.common.networkservices.participant;

import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.ServiceCache;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class NetworkParticipantServiceImpl implements NetworkParticipantService {

    private static final String NETWORK_SERVICE_KEY = "network-participants";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final ServiceCache<String, NetworkParticipant> scacCodeToParticipantCache;

    @Inject
    public NetworkParticipantServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        this.scacCodeToParticipantCache = new ServiceCache<>(createCacheLoaderForScacCodeToParticipantCache());
    }

    @Override
    @ExternalCall
    public List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query) {
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(query.toMap());

        final List<NetworkParticipant> participants = client.get(
                serviceDefinition.getUri(),
                params,
                new GenericType<List<NetworkParticipant>>() {
                });
        return Optional.ofNullable(participants).orElse(Collections.emptyList());
    }

    @ExternalCall
    public Optional<NetworkParticipant> getByScacCode(String scacCode) {
        // if absent then trigger cache loader to load from network service
        return scacCodeToParticipantCache.getValue(scacCode);
    }

    private CacheLoader<String, Optional<NetworkParticipant>> createCacheLoaderForScacCodeToParticipantCache() {
        final NetworkParticipantServiceImpl service = this;
        return new CacheLoader<String, Optional<NetworkParticipant>>() {
            @Override
            public Optional<NetworkParticipant> load(final String scacCode) throws Exception {
                NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                        .scacCode(scacCode)
                        .build();
                final List<NetworkParticipant> networkParticipants = service.getNetworkParticipants(query);

                return service.getSingleResult(networkParticipants);
            }
        };
    }

    @ExternalCall
    public Optional<NetworkParticipant> getByInttraCompanyId(String inttraCompanyId) {
        final NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .inttraCompanyId(inttraCompanyId)
                .build();
        final List<NetworkParticipant> networkParticipants = this.getNetworkParticipants(query);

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
