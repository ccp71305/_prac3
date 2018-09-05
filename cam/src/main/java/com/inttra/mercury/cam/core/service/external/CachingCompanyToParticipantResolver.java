package com.inttra.mercury.cam.core.service.external;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Singleton
@Slf4j
public class CachingCompanyToParticipantResolver {
    private final LoadingCache<Integer, Optional<NetworkParticipant>> networkParticipantCache;

    @Inject
    public CachingCompanyToParticipantResolver(NetworkParticipantServiceClient participantServiceClient) {
        networkParticipantCache = CacheBuilder.newBuilder()
                .expireAfterAccess(1, TimeUnit.MINUTES)
                .build(new CacheLoader<Integer, Optional<NetworkParticipant>>() {
                    @Override
                    public Optional<NetworkParticipant> load(Integer inttraCompanyId) throws Exception {
                        return participantServiceClient.getNetworkParticipantByInttraCompanyId(inttraCompanyId);
                    }
                });
    }

    public Optional<NetworkParticipant> getNetworkParticipantByInttraCompanyId(final Integer inttraCompanyId) {
        try {
            return networkParticipantCache.get(inttraCompanyId);
        } catch (ExecutionException e) {
            log.error("Cannot get network participant.", e);
            throw new RuntimeException("Cannot get network participant.", e);
        }
    }

    public Integer getGlobalParticipantId(final Integer inttraCompanyId) throws NetworkParticipantNotFoundException {
        Optional<NetworkParticipant> participant = getNetworkParticipantByInttraCompanyId(inttraCompanyId);
        return participant.map(NetworkParticipantServiceClient::getGlobalParticipantId)
                .orElseThrow(() -> new NetworkParticipantNotFoundException(inttraCompanyId));
    }
}
