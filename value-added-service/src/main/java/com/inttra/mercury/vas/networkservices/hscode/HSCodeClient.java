package com.inttra.mercury.vas.networkservices.hscode;

import com.google.common.base.Strings;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.vas.common.ServiceCache;
import com.inttra.mercury.vas.common.SharedUtil;
import com.inttra.mercury.vas.networkservices.NetworkClient;
import com.inttra.mercury.vas.networkservices.hscode.model.HSCode;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.ParametersAreNonnullByDefault;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Optional;

/**
 * handles retrieving geography (location data) from network services
 */
@Slf4j
public class HSCodeClient {
    private static final String HSCODE_SERVICE_NAME = "hscode";
    private static final String SEARCH_PATH = "/search";
    private static final GenericType<List<HSCode>> HSCODE_LIST_TYPE = new GenericType<List<HSCode>>() {
    };

    private final NetworkClient networkClient;
    private final ServiceCache<String, Optional<HSCode>> cacheByHSCode;
    private final String searchUrl;

    @Inject
    public HSCodeClient(@Named(HSCODE_SERVICE_NAME) final ServiceDefinition hsCodeServiceDefinition,
                        final NetworkClient networkClient) {
        this.networkClient = networkClient;
        this.searchUrl = SharedUtil.joinWithSlash(hsCodeServiceDefinition.getUri(), SEARCH_PATH);
        this.cacheByHSCode = new ServiceCache<>(createCacheByHSCode());
    }

    /**
     * Search for HS Codes by code
     *
     * @param hsCode HS Code value
     * @return INTTRA HSCode  if found, null if not found
     */
    public HSCode getHSCode(String hsCode) {
        if (Strings.isNullOrEmpty(hsCode)) {
            return null;
        }
        return cacheByHSCode.getValue(hsCode).orElse(null);
    }

    /**
     * Cache HS Code by code
     */
    private CacheLoader<String, Optional<HSCode>> createCacheByHSCode() {
        return new CacheLoader<String, Optional<HSCode>>() {
            @Override
            @ParametersAreNonnullByDefault
            public Optional<HSCode> load(final String hsCode) throws Exception {
                final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
                params.add("input", hsCode);

                List<HSCode> hsCodeList = networkClient.get(
                        searchUrl,
                        params,
                        HSCODE_LIST_TYPE);
                return hsCodeList == null || hsCodeList.isEmpty() || hsCodeList.get(0) == null ?
                        Optional.empty() : Optional.of(hsCodeList.get(0));
            }
        };
    }
}
