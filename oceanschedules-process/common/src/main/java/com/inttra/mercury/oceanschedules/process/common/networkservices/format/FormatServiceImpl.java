package com.inttra.mercury.oceanschedules.process.common.networkservices.format;

import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.common.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.process.common.networkservices.ServiceCache;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.Form;
import javax.ws.rs.core.GenericType;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class FormatServiceImpl implements FormatService {
    private final String FORMAT_SERVICE_KEY = "format";

    private final NetworkServiceClient client;
    private final ServiceDefinition formatServiceDefinition;
    private final ServiceCache<String, Format> formatIdToFormatCache;

    @Inject
    public FormatServiceImpl(@Named(FORMAT_SERVICE_KEY) final ServiceDefinition formatServiceDefinition,
                             final NetworkServiceClient client) {
        this.client = client;
        this.formatServiceDefinition = formatServiceDefinition;
        this.formatIdToFormatCache = new ServiceCache<>(createCacheLoaderForFormatIdToFormatCache());
    }

    @Override
    @ExternalCall
    public Optional<Format> findFormat(String id) {
        return formatIdToFormatCache.getValue(id);
        //return client.get(formatServiceDefinition.getUri() + "/" + id, null, Format.class);
    }

    private CacheLoader<String, Optional<Format>> createCacheLoaderForFormatIdToFormatCache() {
        return new CacheLoader<String, Optional<Format>>() {
            @Override
            public Optional<Format> load(final String id) throws Exception {
                final Format format = client.get(formatServiceDefinition.getUri() + "/" + id, null, Format.class);

                if (format == null) {
                    return Optional.empty();
                } else {
                    return Optional.ofNullable(format);
                }
            }
        };
    }
}
