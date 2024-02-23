package com.inttra.mercury.vas.client.hapaglloyd;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.vas.client.ExternalClient;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.config.ExternalServiceDefinition;
import com.inttra.mercury.vas.model.hapaglloyd.auth.AuthRequest;
import com.inttra.mercury.vas.model.hapaglloyd.auth.AuthResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Singleton
public class HapaglloydAuthClient {
    public static final String AUTH_TOKEN_CACHE_KEY = "AuthToken";
    private static final String SERVICE_KEY_NAME = "hapaglloydAuth";
    private static final String EXT = "ext";
    private final ExternalClient client;
    private final ExternalServiceDefinition serviceDefinition;
    private final MultivaluedMap<String, Object> authRequestHeaders;
    private final String userId;
    private final String password;
    private final LoadingCache<String, String> hapagAuthCache;

    @Inject
    public HapaglloydAuthClient(@Named(SERVICE_KEY_NAME) ExternalServiceDefinition serviceDefinition,
                                ExternalClient client) {
        this.client = client;
        this.serviceDefinition = serviceDefinition;
        authRequestHeaders = SharedUtil.convertMapToMultivaluedMap(serviceDefinition.getHeaders());
        serviceDefinition.getHeaders().forEach((key, value) -> log.debug(key + ":" + value));
        userId = serviceDefinition.getUserId();
        password = serviceDefinition.getPassword();

        if (StringUtils.isBlank(userId) || StringUtils.isBlank(password) || authRequestHeaders == null || authRequestHeaders.size() == 0) {
            throw new IllegalArgumentException("Missing authentication parameters for HapagLloyd");
        }

        hapagAuthCache = CacheBuilder.newBuilder()
                .expireAfterWrite(serviceDefinition.getCacheTimeout(), TimeUnit.MINUTES)
                .build(createCacheLoaderForAuthToken());
    }

    public String getToken() throws ExecutionException {
        return hapagAuthCache.get(AUTH_TOKEN_CACHE_KEY);
    }

    /**
     * Cache Geography by UN Location Code
     */
    private CacheLoader<String, String> createCacheLoaderForAuthToken() {
        return new CacheLoader<>() {
            @Override
            public String load(final String test) {
                AuthRequest authRequest = AuthRequest.builder()
                        .userId(userId)
                        .password(password)
                        .orgUnit(EXT)
                        .build();
                AuthResponse authResponse = client.makeApiCall(serviceDefinition.getMethod(),
                        serviceDefinition.getUri(),
                        serviceDefinition.getRetries(),
                        authRequestHeaders,
                        null,
                        (request) -> request.post(Entity.json(authRequest), AuthResponse.class));
                if (authResponse == null || StringUtils.isBlank(authResponse.getToken())) {
                    throw new WebApplicationException("Could not retrieve Hapaglloyd Auth token", Response.Status.FORBIDDEN);
                }
                return authResponse.getToken();
            }
        };
    }
}
