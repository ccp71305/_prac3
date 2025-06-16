package com.inttra.mercury.webbl.networkservices.integrationprofileformat;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.util.concurrent.UncheckedExecutionException;
import com.google.inject.Inject;
import com.inttra.mercury.webbl.externalwrapper.exception.RecoverableException;
import com.inttra.mercury.webbl.model.integrationprofileformat.IntegrationProfileFormat;
import com.inttra.mercury.webbl.networkservices.NetworkServicesException;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public class CacheIntegrationProfileFormatService {
    private static final int CACHE_EXPIRY_IN_MINUTES = 90;
    private static final int CACHE_MAX_SIZE = 1000;
    private final LoadingCache<String, IntegrationProfileFormat> ipfCache;

    @Inject
    public CacheIntegrationProfileFormatService(IntegrationProfileFormatService ipfService) {
        this.ipfCache = CacheBuilder.newBuilder()
                .expireAfterWrite(CACHE_EXPIRY_IN_MINUTES, TimeUnit.MINUTES)
                .maximumSize(CACHE_MAX_SIZE).build(new CacheLoader<String, IntegrationProfileFormat>() {
                    public IntegrationProfileFormat load(String ipfId) {
                        return ipfService.getIntegrationProfileFormat(ipfId);
                    }
                });
    }

    public IntegrationProfileFormat getIntegrationProfileFormat(String companyId) {
        try {
            return ipfCache.get(companyId);
        } catch (ExecutionException | UncheckedExecutionException e) {
            if (e.getCause() instanceof RecoverableException) throw new RecoverableException(e.getMessage(), e);
            throw new NetworkServicesException(e);
        }
    }
}

