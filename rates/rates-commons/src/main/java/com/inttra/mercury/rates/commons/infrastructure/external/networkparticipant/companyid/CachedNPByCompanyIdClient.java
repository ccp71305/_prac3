package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.companyid;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.dropwizard.CachingConfig;
import com.inttra.mercury.rates.commons.infrastructure.external.CacheFactory;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipantNotFoundException;
import com.inttra.mercury.rates.commons.infrastructure.metrics.CacheMetrics;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Nonnull;
import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class CachedNPByCompanyIdClient implements NetworkParticipantByCompanyIdClient {
    private final LoadingCache<Integer, NetworkParticipant> cachedNetworkParticipant;

    @Inject
    public CachedNPByCompanyIdClient(CacheMetrics metrics, NetworkParticipantByCompanyIdClient client, CachingConfig config) {
        cachedNetworkParticipant = CacheFactory.create(metrics, config, new CacheLoader<Integer, NetworkParticipant>() {
            @Override
            public NetworkParticipant load(@Nonnull Integer key) throws NetworkParticipantNotFoundException {
                return client.getNetworkParticipantByInttraCompanyId(key);
            }
        });
    }

    @Override
    public NetworkParticipant getNetworkParticipantByInttraCompanyId(Integer inttraCompanyId) throws NetworkParticipantNotFoundException {
        if (inttraCompanyId == null) {
            throw new NetworkParticipantNotFoundException("Cannot resolve participant by empty value");
        }
        try {
            return cachedNetworkParticipant.get(inttraCompanyId);
        } catch (ExecutionException e) {
            log.error("Failed to get NetworkParticipant from cache", e);
            throw new NetworkParticipantNotFoundException(e.getMessage());
        }
    }
}
