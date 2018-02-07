package com.inttra.mercury.booking.networkservices.participant;

import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.extern.slf4j.Slf4j;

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
    private final ServiceCache<NetworkParticipant> companyIdToParticipantCache;

    @Inject
    public NetworkParticipantServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        final NetworkParticipantServiceImpl service = this;
        this.companyIdToParticipantCache = new ServiceCache<>(new CacheLoader<String, Optional<NetworkParticipant>>() {
                    @Override
                    public Optional<NetworkParticipant> load(final String key) throws Exception {
                        return service.getByInttraCompanyId(key);
                    }
                });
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

    public Optional<NetworkParticipant> getByInttraCompanyIdFromCache(String inttraCompanyId) {
        // if absent then trigger cache loader to load from network service
        return companyIdToParticipantCache.getValue(inttraCompanyId);
    }

    @ExternalCall
    private Optional<NetworkParticipant> getByInttraCompanyId(String inttraCompanyId) {
        NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                .inttraCompanyId(inttraCompanyId)
                .build();
        List<NetworkParticipant> networkParticipants = this.getNetworkParticipants(query);

        if (networkParticipants == null || networkParticipants.size() == 0) {
            return Optional.empty();
        } else if (networkParticipants.size() == 1) {
            return Optional.ofNullable(networkParticipants.get(0));
        } else {
            throw new IllegalStateException(
                    String.format("Found multiple NetworkParticipant objects with id type %s and id %s", "inttraCompanyId",
                            inttraCompanyId));
        }
    }
}
