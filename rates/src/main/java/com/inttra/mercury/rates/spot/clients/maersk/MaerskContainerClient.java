package com.inttra.mercury.rates.spot.clients.maersk;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.rates.common.JsonUtil;
import com.inttra.mercury.rates.common.ServiceCache;
import com.inttra.mercury.rates.config.ExternalServiceDefinition;
import com.inttra.mercury.rates.spot.clients.ExternalClient;
import com.inttra.mercury.rates.spot.clients.ExternalRequest;
import com.inttra.mercury.rates.spot.model.maersk.Container;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.ParametersAreNonnullByDefault;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

@Slf4j
public class MaerskContainerClient {
    private static final String SERVICE_NAME = "maersk-container-types";
    private static final String SPOT_RATES_CONTAINER_TYPES_JSON = "spotrates/containertypes.json";
    private static final String CACHE_KEY = "containers";

    private final ExternalServiceDefinition containerDefinition;
    private final ExternalClient externalClient;
    private final ExternalRequest<List<Container>> externalRequest;
    private final ServiceCache<String, List<Container>> cacheAllContainers;
    private final MultivaluedMap<String, Object> headers;

    @Inject
    public MaerskContainerClient(@Named(SERVICE_NAME) final ExternalServiceDefinition containerDefinition,
                                 ExternalClient externalClient) {
        this.containerDefinition = containerDefinition;
        this.externalClient = externalClient;
        this.externalClient.setConnectionTimeout(containerDefinition.getConnectTimeout());
        this.externalClient.setReadTimeout(containerDefinition.getReadTimeout());
        this.externalRequest = externalClient.createRequest(containerDefinition.getMethod());
        this.cacheAllContainers = new ServiceCache<>(createCacheAllContainers());

        this.headers = new MultivaluedHashMap<>(containerDefinition.getHeaders());
        if ( !areHeadersValid(headers)) {
            throw new IllegalArgumentException("Maersk Container API Token is not Configured");
        }

        // preload containers
        this.getContainers();
    }

    public List<Container> getContainers() {
        return cacheAllContainers.getValue(CACHE_KEY);
    }

    /**
     * Cache List of Container
     */
    private CacheLoader<String, List<Container>> createCacheAllContainers() {
        return new CacheLoader<String, List<Container>>() {
            @Override
            @ParametersAreNonnullByDefault
            public List<Container> load(final String dummyValue) throws Exception {
                List<Container> containers = externalRequest.apply(
                        containerDefinition.getUri(),
                        null,
                        headers,
                        containerDefinition.getRetries(),
                        new GenericType<List<Container>>() {});
                if (containers == null || containers.isEmpty()) {
                    log.warn("Maersk container request failed. Using default list");
                    return getDefaultContainerList();
                }
                return containers;
            }
        };
    }

    private boolean areHeadersValid(MultivaluedMap<String, Object> headers) {
        if (headers == null || headers.isEmpty()) {
            return false;
        }
        for (Map.Entry<String, List<Object>> entry : headers.entrySet()) {
            if (StringUtils.isBlank(entry.getKey()) || entry.getValue() == null || entry.getValue().isEmpty()) {
                return false;
            }
            for (Object value : entry.getValue()) {
                if (StringUtils.isBlank((String) value)) {
                    return false;
                }
            }
        }
        return true;
    }

    private List<Container> getDefaultContainerList() {
        String containerListAsString = getResourceAsString(SPOT_RATES_CONTAINER_TYPES_JSON);
        return JsonUtil.fromJsonArrayString(getResourceAsString(SPOT_RATES_CONTAINER_TYPES_JSON), new TypeReference<List<Container>>() {});
    }

    private String getResourceAsString(String resource) {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(resource);
             Scanner scanner = new Scanner(inputStream).useDelimiter("\\A")) {
            return scanner.hasNext() ? scanner.next() : "";
        } catch (IOException e) {
            throw new IllegalArgumentException(String.format("Could not access resource %s", resource), e);
        }
    }

}
