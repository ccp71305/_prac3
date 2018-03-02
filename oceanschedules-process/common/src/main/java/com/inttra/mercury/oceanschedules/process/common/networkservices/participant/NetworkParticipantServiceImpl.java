package com.inttra.mercury.oceanschedules.process.common.networkservices.participant;

import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.ServiceCache;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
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
    private static final String GEOGRAPHY_KEY = "geography";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final ServiceDefinition geoDefinition;
    private final ServiceCache<String, NetworkParticipant> scacCodeToParticipantCache;
    private final ServiceCache<String, Geography> locationCodeToGographyCache;

    @Inject
    public NetworkParticipantServiceImpl(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                                         @Named(GEOGRAPHY_KEY) final ServiceDefinition geoDefinition,
                                         final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        this.geoDefinition = geoDefinition;
        this.scacCodeToParticipantCache = new ServiceCache<>(createCacheLoaderForScacCodeToParticipantCache());
        this.locationCodeToGographyCache = new ServiceCache<>(createCacheLoaderForLocationCodeToGeographyCache());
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
    public Optional<Geography> getByLocationCode(String code) {
        // if absent then trigger cache loader to load from geography service
        return locationCodeToGographyCache.getValue(code);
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

    private Optional<NetworkParticipant> getSingleResult(List<NetworkParticipant> networkParticipants) {
        if (networkParticipants == null || networkParticipants.size() == 0) {
            return Optional.empty();
        } else if (networkParticipants.size() == 1) {
            return Optional.ofNullable(networkParticipants.get(0));
        } else {
            throw new IllegalStateException("Found multiple NetworkParticipant objects");
        }
    }

    private CacheLoader<String, Optional<Geography>> createCacheLoaderForLocationCodeToGeographyCache() {
        return new CacheLoader<String, Optional<Geography>>() {
            @Override
            public Optional<Geography> load(final String code) throws Exception {
                final List<Geography> geography = client.get(geoDefinition.getUri() + "/" + code, null, new GenericType<List<Geography>>(){});

                if (geography == null || geography.isEmpty()) {
                    return Optional.empty();
                } else {
                    return Optional.ofNullable(geography.get(0));
                }
            }
        };
    }
}
