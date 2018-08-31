package com.inttra.mercury.booking.networkservices.participant;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.networkservices.ServiceCache;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Singleton
public class ParticipantCacheFactory {


    private NetworkParticipantServiceImpl networkParticipantService;

    @Inject
    public ParticipantCacheFactory(NetworkParticipantServiceImpl networkParticipantService) {
        this.networkParticipantService = networkParticipantService;
    }

    public ServiceCache<String, NetworkParticipant> createCompanyIdToParticipantCache() {
        return new ServiceCache<>(CacheBuilder.newBuilder()
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .build(new CacheLoader<String, Optional<NetworkParticipant>>() {
                @Override
                public Optional<NetworkParticipant> load(final String inttraCompanyId) throws Exception {
                    NetworkParticipantQuery query = NetworkParticipantQuery.builder()
                            .inttraCompanyId(inttraCompanyId)
                            .build();
                    final List<NetworkParticipant> networkParticipants = networkParticipantService.getNetworkParticipants(query);

                    return networkParticipantService.getSingleResult(networkParticipants);
                }
            }));
    }
}
