package com.inttra.mercury.oceanschedules.client.external.maersk;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.oceanschedules.client.SimpleClient;
import com.inttra.mercury.oceanschedules.client.external.ExternalApi;
import com.inttra.mercury.oceanschedules.client.external.maersk.model.MaerskLocation;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.util.List;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.MAERSK_LOCATION_KEY;

@Singleton
@Slf4j
public class MaerskLocationClient {
    private static final GenericType<List<MaerskLocation>> responseType = new GenericType<List<MaerskLocation>>(){};
    private final SimpleClient client;
    private final ExternalServiceDefinition serviceDefinition;
    private final ExternalApi<List<MaerskLocation>> externalApi;
    private final MultivaluedMap<String, Object> headers;

    @Inject
    public MaerskLocationClient(@Named(MAERSK_LOCATION_KEY) ExternalServiceDefinition externalServiceDefinition,
                                SimpleClient client) {
        this.client = client;
        this.serviceDefinition = externalServiceDefinition;

        this.headers = (this.serviceDefinition.getHeaders() != null)
                        ? new MultivaluedHashMap<>(this.serviceDefinition.getHeaders())
                        : null;

        String method = serviceDefinition.getMethod();
        if (HttpMethod.GET.equalsIgnoreCase(method)) {
            externalApi = this.client::get;
        } else if (HttpMethod.POST.equalsIgnoreCase(method)) {
            externalApi = this.client::post;
        } else {
            throw new IllegalArgumentException(String.format("Invalid method type %s was given for External Service Config %s", method, externalServiceDefinition.getName()));
        }

    }
    @WithLocalCache(cacheName = "MAERSK_LOCATION_CACHE", maximumSize = 10000, expireAfterWriteInMinutes = 600)
    public MaerskLocation resolveLocation(String unlocCode) {
        if (StringUtils.isEmpty(unlocCode)) {
            log.warn("UNLoc Code must be provided");
            return null;
        }
        MultivaluedMap<String, Object> params = new MultivaluedHashMap<>();
        params.putSingle("UNLocationCode", unlocCode);
        List<MaerskLocation> locations = null;
        try {
            locations = externalApi.apply(serviceDefinition.getUri(),
                    params,
                    serviceDefinition.getRetry(),
                    headers,
                    responseType);
        } catch (Exception e) {
            log.warn("Failed to retrieve Maersk location for UNLOC Code {}", unlocCode, e);
        }
        MaerskLocation maerskLocation = null;
        if (locations != null && !locations.isEmpty() && locations.get(0) != null) {
            maerskLocation = locations.get(0);
        }
        return maerskLocation;
    }

}
