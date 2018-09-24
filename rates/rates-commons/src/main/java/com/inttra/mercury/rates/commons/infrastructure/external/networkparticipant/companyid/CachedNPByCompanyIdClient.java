package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.companyid;

import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.CacheFactory;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class CachedNPByCompanyIdClient implements NetworkParticipantByCompanyIdClient {
    private final LoadingCache<Integer, Optional<NetworkParticipant>> cachedNetworkParticipant;

    @Inject
    public CachedNPByCompanyIdClient(CacheMetrics metrics, NetworkParticipantByCompanyIdClient client, CachingConfig config) {
        cachedNetworkParticipant = CacheFactory.create(metrics, config, client::getNetworkParticipantByInttraCompanyId);
    }

    @Override
    public Optional<NetworkParticipant> getNetworkParticipantByInttraCompanyId(Integer inttraCompanyId) {
        if (inttraCompanyId == null) {
            return Optional.empty();
        }
        try {
            return cachedNetworkParticipant.get(inttraCompanyId);
        } catch (ExecutionException e) {
            log.error("Failed to get NetworkParticipant from cache", e);
            throw new RuntimeException(e);
        }
    }
}
