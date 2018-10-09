package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.scac;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByScacClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.CacheFactory;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipantNotFoundException;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.extern.slf4j.Slf4j;

import static org.apache.commons.lang3.StringUtils.isBlank;

@Slf4j
@Singleton
public class CachedNPByScacClient implements NetworkParticipantByScacClient {
    private final LoadingCache<String, NetworkParticipant> cachedNetworkParticipant;

    @Inject
    public CachedNPByScacClient(CacheMetrics metrics, NetworkParticipantByScacClient client, CachingConfig config) {
        cachedNetworkParticipant = CacheFactory.create(metrics, config, new CacheLoader<String, NetworkParticipant>() {
            @Override
            public NetworkParticipant load(String key) throws NetworkParticipantNotFoundException {
                return client.getNetworkParticipantByScac(key);
            }
        });
    }

    @Override
    public NetworkParticipant getNetworkParticipantByScac(String scac) throws NetworkParticipantNotFoundException {
        if (isBlank(scac)) {
            throw new NetworkParticipantNotFoundException("Scac cannot be blank");
        }
        try {
            return cachedNetworkParticipant.get(scac);
        } catch (Exception e) {
            log.error("Failed to get NetworkParticipant from cache", e);
            throw new NetworkParticipantNotFoundException(e.getMessage());
        }
    }
}
