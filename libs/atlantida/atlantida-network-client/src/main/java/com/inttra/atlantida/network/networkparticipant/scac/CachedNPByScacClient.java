package com.inttra.atlantida.network.networkparticipant.scac;

import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.cache.CacheFactory;
import com.inttra.atlantida.network.cache.CachingConfig;
import com.inttra.atlantida.network.participant.NetworkParticipant;
import com.inttra.atlantida.network.participant.NetworkParticipantByScacClient;
import com.inttra.atlantida.network.participant.NetworkParticipantNotFoundException;
import lombok.extern.slf4j.Slf4j;

import static com.inttra.atlantida.helper.Predicates.isBlank;

@Slf4j
@Singleton
public class CachedNPByScacClient implements NetworkParticipantByScacClient {
    private final LoadingCache<String, NetworkParticipant> cachedNetworkParticipant;

    @Inject
    public CachedNPByScacClient(@Bindings.Retryer NetworkParticipantByScacClient client,
                                CacheFactory cacheFactory,
                                CachingConfig config) {
        cachedNetworkParticipant = cacheFactory.create(config, "networkParticipantByScac",
                new CacheLoader<String, NetworkParticipant>() {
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
