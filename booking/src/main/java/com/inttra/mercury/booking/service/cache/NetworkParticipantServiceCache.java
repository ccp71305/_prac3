package com.inttra.mercury.booking.service.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantQuery;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Singleton
@Slf4j
public class NetworkParticipantServiceCache {
    private static final int EXPIRATION_TIME = 10; // minutes
    private final LoadingCache<String, Optional<NetworkParticipant>> networkParticipantCache;

    @Inject
    public NetworkParticipantServiceCache(final NetworkParticipantServiceImpl networkParticipantService) {
        this.networkParticipantCache = CacheBuilder.newBuilder()
            .expireAfterAccess(EXPIRATION_TIME, TimeUnit.MINUTES)
            .build(new CacheLoader<String, Optional<NetworkParticipant>>() {
                @Override
                public Optional<NetworkParticipant> load(final String inttraCompanyId) throws Exception {
                    return this.getByInttraCompanyId(inttraCompanyId);
                }

                private Optional<NetworkParticipant> getByInttraCompanyId(String inttraCompanyId) {
                    NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                            .inttraCompanyId(inttraCompanyId)
                            .build();
                    List<NetworkParticipant> networkParticipants = networkParticipantService.getNetworkParticipants(query);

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
            });
    }

    public Optional<NetworkParticipant> getNetworkParticipantByInttraCompanyId(final String inttraCompanyId) {
        try {
            return networkParticipantCache.get(inttraCompanyId);
        } catch (ExecutionException e) {
            log.warn("Cannot get network participant.", e);
            throw new RuntimeException("Cannot get network participant.", e);
        }
    }

}
