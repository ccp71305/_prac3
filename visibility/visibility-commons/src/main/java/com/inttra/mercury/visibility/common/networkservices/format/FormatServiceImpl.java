package com.inttra.mercury.visibility.common.networkservices.format;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class FormatServiceImpl implements FormatService {
    private final String FORMAT_SERVICE_KEY = "format";
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;

    @Inject
    public FormatServiceImpl(@Named(FORMAT_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                             final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @Override
    @WithLocalCache(cacheName = "FORMAT_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 120, enableMetrics = true)
    public Format getFormat(String id)  {
        return client.get(serviceDefinition.getUri() + "/" + id, null, Format.class).orElse(null);
    }
}
