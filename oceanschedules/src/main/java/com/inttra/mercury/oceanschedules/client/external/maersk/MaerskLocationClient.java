package com.inttra.mercury.oceanschedules.client.external.maersk;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.oceanschedules.client.external.cma.model.CmaResult;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.core.GenericType;
import java.util.List;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.MAERSK_LOCATION_KEY;

@Singleton
@Slf4j
public class MaerskLocationClient {
    private static final GenericType<List<CmaResult>> responseType = new GenericType<List<CmaResult>>(){};
    private final Client client;
    private final ExternalServiceDefinition serviceDefinition;
    @Inject
    public MaerskLocationClient(@Named(MAERSK_LOCATION_KEY) ExternalServiceDefinition externalServiceDefinition,
                                Client client) {
        this.client = client;
        this.serviceDefinition = externalServiceDefinition;
    }
    @WithLocalCache(cacheName = "MAERSK_LOCATION_CACHE", maximumSize = 10000, expireAfterWriteInMinutes = 600)
    public String resolveLocationName(String unlocCode) {
        return "sample";
    }

}
