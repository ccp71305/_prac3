package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.scac;

import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByScacClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.CacheFactory;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Slf4j
@Singleton
public class CachedNPByScacClient implements NetworkParticipantByScacClient {
    private final LoadingCache<String, Optional<NetworkParticipant>> cachedNetworkParticipant;

    @Inject
    public CachedNPByScacClient(CacheMetrics metrics, NetworkParticipantByScacClient client, CachingConfig config) {
        cachedNetworkParticipant = CacheFactory.create(metrics, config, client::getNetworkParticipantByScac);
    }

    @Override
    public Optional<NetworkParticipant> getNetworkParticipantByScac(String scac) {
        if (isBlank(scac)) {
            return Optional.empty();
        }
        try {
            return cachedNetworkParticipant.get(scac);
        } catch (ExecutionException e) {
            log.error("Failed to get NetworkParticipant from cache", e);
            throw new RuntimeException(e);
        }
    }
}
