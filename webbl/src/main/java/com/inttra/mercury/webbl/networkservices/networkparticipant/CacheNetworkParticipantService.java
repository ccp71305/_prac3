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
    private static final int CACHE_EXPIRY_IN_MINUTES = 120;
    private static final int CACHE_MAX_SIZE = 1000;
    private final LoadingCache<String, Optional<NetworkParticipant>> networkParticipantCompanyIdCache;
    private final LoadingCache<String, Optional<NetworkParticipant>> networkParticipantSCACCodeCache;
    private final LoadingCache<AliasCacheKey, Optional<NetworkParticipant>> networkParticipantAliasCache;

    @Inject
    public CacheNetworkParticipantService(NetworkParticipantService networkParticipantService) {
        this.networkParticipantCompanyIdCache = CacheBuilder.newBuilder()
                .expireAfterWrite(CACHE_EXPIRY_IN_MINUTES, TimeUnit.MINUTES)
                .maximumSize(CACHE_MAX_SIZE).build(new CacheLoader<String, Optional<NetworkParticipant>>() {
                    public Optional<NetworkParticipant> load(String companyId) {
                        return networkParticipantService.getNetworkParticipantByCompanyId(companyId);
                    }
                });

        this.networkParticipantSCACCodeCache = CacheBuilder.newBuilder()
                .expireAfterWrite(CACHE_EXPIRY_IN_MINUTES, TimeUnit.MINUTES)
                .maximumSize(CACHE_MAX_SIZE).build(new CacheLoader<String, Optional<NetworkParticipant>>() {
                    public Optional<NetworkParticipant> load(String scacCode) {
                        return networkParticipantService.getNetworkParticipantBySCACCode(scacCode);
                    }
                });

        this.networkParticipantAliasCache =  CacheBuilder.newBuilder()
                .expireAfterWrite(CACHE_EXPIRY_IN_MINUTES, TimeUnit.MINUTES)
                .maximumSize(CACHE_MAX_SIZE)
                .build(new CacheLoader<AliasCacheKey, Optional<NetworkParticipant>>() {
                    @Override
                    public Optional<NetworkParticipant> load(AliasCacheKey key) {
                        return networkParticipantService.getNetworkParticipantByAlias(key);
                    }
                });
    }

    public Optional<NetworkParticipant> getNetworkParticipantByCompanyId(String companyId) {
        try {
            return networkParticipantCompanyIdCache.get(companyId);
        } catch (ExecutionException | UncheckedExecutionException e) {
            if (e.getCause() instanceof RecoverableException) throw new RecoverableException(e.getMessage(), e);
            throw new NetworkServicesException(e);
        }
    }

    public Optional<NetworkParticipant> getNetworkParticipantBySCACCode(String scacCode) {
        try {
            return networkParticipantSCACCodeCache.get(scacCode);
        } catch (ExecutionException | UncheckedExecutionException e) {
            if (e.getCause() instanceof RecoverableException) throw new RecoverableException(e.getMessage(), e);
            throw new NetworkServicesException(e);
        }
    }

    public Optional<NetworkParticipant> getNetworkParticipantByAlias(AliasCacheKey cacheKey) {
        try {
            return networkParticipantAliasCache.get(cacheKey);
        } catch (ExecutionException | UncheckedExecutionException e) {
            if (e.getCause() instanceof RecoverableException) throw new RecoverableException(e.getMessage(), e);
            throw new NetworkServicesException(e);
        }
    }
}
