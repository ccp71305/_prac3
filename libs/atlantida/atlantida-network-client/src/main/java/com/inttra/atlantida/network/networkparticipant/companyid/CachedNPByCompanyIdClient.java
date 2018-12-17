package com.inttra.atlantida.network.networkparticipant.companyid;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.cache.CacheFactory;
import com.inttra.atlantida.network.cache.CachingConfig;
import com.inttra.atlantida.network.participant.NetworkParticipant;
import com.inttra.atlantida.network.participant.NetworkParticipantByCompanyIdClient;
import com.inttra.atlantida.network.participant.NetworkParticipantNotFoundException;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Nonnull;

@Slf4j
@Singleton
public class CachedNPByCompanyIdClient implements NetworkParticipantByCompanyIdClient {
    private final LoadingCache<Integer, NetworkParticipant> cachedNetworkParticipant;

    @Inject
    public CachedNPByCompanyIdClient(@Bindings.Retryer NetworkParticipantByCompanyIdClient client,
                                     CacheFactory cacheFactory,
                                     CachingConfig config) {
        cachedNetworkParticipant = cacheFactory.create(config, "networkParticipantByCompanyId",
                new CacheLoader<Integer, NetworkParticipant>() {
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
