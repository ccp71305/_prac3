package com.inttra.mercury.txtracking.networkServices;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.txtracking.report.NetworkServiceClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.core.GenericType;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Singleton
public class ContainerEventService {
    private final GenericType<List<Map<String, Object>>> RETURN_TYPE = new GenericType<>(){};
    private final NetworkServiceClient client;
    private final ServiceDefinition serviceDefinition;
    private final String NETWORK_SERVICE_KEY = "visibility-container-event";

    @Inject
    public ContainerEventService(@Named(NETWORK_SERVICE_KEY) final ServiceDefinition serviceDefinition,
                               final NetworkServiceClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
    }

    @WithLocalCache(cacheName = "CE_CACHE", maximumSize = 1500, expireAfterWriteInMinutes = 15, enableMetrics = true)
    public Optional<Map<String, Object>> getContainerEventAsMap(String containerEventId) {
        if (StringUtils.isNotBlank(containerEventId)) {
            String serviceUri = serviceDefinition.getUri() + "/" + containerEventId;
            List<Map<String, Object>> containerEventIdsAsMap = client.get(serviceUri, null, RETURN_TYPE).orElse(Collections.emptyList());
            if (containerEventIdsAsMap.size() > 0) {
                return Optional.of(containerEventIdsAsMap.get(0));
            }
        }
        return Optional.empty();
    }

}
