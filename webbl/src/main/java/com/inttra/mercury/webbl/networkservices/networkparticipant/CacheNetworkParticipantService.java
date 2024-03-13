package com.inttra.mercury.webbl.networkservices.networkparticipant;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.util.concurrent.UncheckedExecutionException;
import com.google.inject.Inject;
import com.inttra.mercury.webbl.externalwrapper.exception.RecoverableException;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.networkservices.NetworkServicesException;

import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public class CacheNetworkParticipantService {
    private static final int CACHE_EXPIRY_IN_MINUTES = 15;
    private static final int CACHE_MAX_SIZE = 1000;
    private final LoadingCache<String, Optional<NetworkParticipant>> networkParticipantLoadingCache;

    @Inject
    public CacheNetworkParticipantService(NetworkParticipantService networkParticipantService) {
        this.networkParticipantLoadingCache = CacheBuilder.newBuilder()
                .expireAfterWrite(CACHE_EXPIRY_IN_MINUTES, TimeUnit.MINUTES)
                .maximumSize(CACHE_MAX_SIZE).build(new CacheLoader<String, Optional<NetworkParticipant>>() {
                    public Optional<NetworkParticipant> load(String companyId) {
                        return networkParticipantService.getNetworkParticipanByCompanyId(companyId);
                    }
                });
    }

    public Optional<NetworkParticipant> getNetworkParticipantByCompanyId(String companyId) {
        try {
            return networkParticipantLoadingCache.get(companyId);
        } catch (ExecutionException | UncheckedExecutionException e) {
            if (e.getCause() instanceof RecoverableException) throw new RecoverableException(e.getMessage(), e);
            throw new NetworkServicesException(e);
        }
    }
}
