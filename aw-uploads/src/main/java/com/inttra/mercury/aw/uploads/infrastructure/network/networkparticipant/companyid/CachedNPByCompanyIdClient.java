package com.inttra.mercury.aw.uploads.infrastructure.network.networkparticipant.companyid;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.infrastructure.caching.CacheMetrics;
import com.inttra.mercury.aw.uploads.infrastructure.caching.CachingConfig;
import com.inttra.mercury.aw.uploads.infrastructure.network.CacheFactory;
import com.inttra.mercury.aw.uploads.infrastructure.network.NetworkParticipantByCompanyIdClient;
import com.inttra.mercury.aw.uploads.infrastructure.network.networkparticipant.NetworkParticipant;
import com.inttra.mercury.aw.uploads.infrastructure.network.networkparticipant.NetworkParticipantNotFoundException;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Nonnull;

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
        } catch (Exception e) {
            log.error("Failed to get NetworkParticipant from cache", e);
            throw new NetworkParticipantNotFoundException(e.getMessage());
        }
    }
}
