package com.inttra.mercury.oceanschedules.client.inttraNetworkServices;

import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.NetworkClientInterface;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class NetworkParticipantServiceImpl implements NetworkClientInterface {

    private static final String NETWORK_SERVICE_KEY = "carrier-data";
    private final NetworkServiceClient client;
    private final ServiceCache<String, List<NetworkParticipant>> networkFunctionCodeToParticipantCache;
    private final String url;

    @Inject
    public NetworkParticipantServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDiscoveryConfig serviceDiscoveryConfig,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.url = getUrlFromServiceDiscoveryConfig(serviceDiscoveryConfig);
        this.networkFunctionCodeToParticipantCache = new ServiceCache<>(createCacheLoaderForNetworkFunctionCodeToParticipantCache());
    }

    public List<NetworkParticipant> getNetworkParticipants(NetworkParticipantQuery query) {
        final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>(query.toMap());

        final List<NetworkParticipant> participants = client.get(
                url,
                params,
                new GenericType<List<NetworkParticipant>>() {
                });
        return Optional.ofNullable(participants).orElse(Collections.emptyList());
    }

    public Optional<List<NetworkParticipant>> getByNetworkFunctionCode(String networkFunctionCode) {
        // if absent then trigger cache loader to load from network service
        return networkFunctionCodeToParticipantCache.getValue(networkFunctionCode);
    }

    private CacheLoader<String, Optional<List<NetworkParticipant>>> createCacheLoaderForNetworkFunctionCodeToParticipantCache() {
        final NetworkParticipantServiceImpl service = this;
        return new CacheLoader<String, Optional<List<NetworkParticipant>>>() {
            @Override
            public Optional<List<NetworkParticipant>> load(final String networkFunctionCode) throws Exception {
                NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                        .networkFunctionCode(networkFunctionCode)
                        .build();
                final List<NetworkParticipant> networkParticipants = service.getNetworkParticipants(query);

                return networkParticipants == null || networkParticipants.isEmpty() ? Optional.empty() : Optional.of(networkParticipants);
            }
        };
    }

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
