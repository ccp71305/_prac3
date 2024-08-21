package com.inttra.mercury.oceanschedules.client.timezone;

import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.client.networkservices.ServiceCache;
import com.inttra.mercury.oceanschedules.client.timezone.auth.TimezoneAuthClient;
import com.inttra.mercury.oceanschedules.client.timezone.auth.model.Token;
import com.inttra.mercury.oceanschedules.client.timezone.model.Result;
import com.inttra.mercury.oceanschedules.client.timezone.model.TimezoneResponseModel;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.TimezoneServiceDefinition;

import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.WebTarget;

import java.util.Optional;

/**
 * Makes POST and GET API calls to Timezone service (e2open's APIs)
 * Handles failures with access tokens (refresh when necessary)
 * Retries
 */
@Slf4j
public class TimezoneServiceClient {
    private final TimezoneAuthClient timezoneAuthClient;
    private final ServiceCache<String, Optional<Result>> cachedTimezoneByUncode;
    private static final String TID = "tId";
    private static final String PLACE = "place";
    private TimezoneServiceDefinition definition;
    private Client client;
    private Optional<Result> TIMEZONE_RESULT = Optional.empty();
    private static final int retries = 2;
    private TimezoneResponseModel timezoneResponse;

    @Inject
    public TimezoneServiceClient(Client client, TimezoneAuthClient timezoneAuthClient, OceanSchedulesConfig osConfig, NetworkServiceClient networkServiceClient) {
        this.client = client;
        this.timezoneAuthClient = timezoneAuthClient;
        this.definition = osConfig.getTimezoneServiceDefinitions();
        this.cachedTimezoneByUncode = new ServiceCache<>(createCacheLoaderForTimezone());
    }

    /**
     * This method searches for a UNLOC code with the corresponding
     * Timezone service endpoint and returns an Timezone Result
     *
     * @param unLocationCode UNLOC code of location
     * @return Timezone data of type Result.
     */
    public Optional<Result> getTimezoneByUnLocode(String unLocationCode) {
        return cachedTimezoneByUncode.getValue(unLocationCode);
    }

    /**
     * Cache TimezoneId by UN Location Code
     */
    private CacheLoader<String, Optional<Result>> createCacheLoaderForTimezone() {
        return new CacheLoader<String, Optional<Result>>() {
            @Override
            public Optional<Result> load(final String unLocCode) {
                for (int i = 0; i < retries; i++) {
                    try {
                        Token token = timezoneAuthClient.getToken();
                        final MultivaluedHashMap<String, Object> headers = new MultivaluedHashMap<>();
                        headers.add("AUTHORIZATION", token.getTokenType() + " " + token.getAccessToken());
                        WebTarget target = client.target(definition.getUri()).queryParam(TID, definition.getTid()).queryParam(PLACE, unLocCode);
                        Response response = target.request().headers(headers).get();
                        log.info("{} request made to {} , with response of {}", HttpMethod.GET, target.getUri().toString(), response.toString());
                        if (200 == response.getStatus()) {
                            timezoneResponse = response.readEntity(TimezoneResponseModel.class);
                            if (timezoneResponse != null && !timezoneResponse.getResult().isEmpty() && timezoneResponse.getResult().get(0) != null) {
                                TIMEZONE_RESULT = Optional.ofNullable(timezoneResponse.getResult().get(0));
                            } else {
                                log.info("Timezone data not present for unlocode {} in the response {}",unLocCode, timezoneResponse);
                            }
                            return TIMEZONE_RESULT;
                        } else {
                            log.error("{} request made to Timezone API is not successful with {} retry {}", HttpMethod.GET, response.getStatusInfo(), i);
                        }
                    } catch (Exception e) {
                        log.warn("Unknown Error calling Timezone API {} for unlocode {}", e.getMessage(), unLocCode);
                        return Optional.empty();
                    }
                }
                log.warn(String.format("Error calling Timezone API for unlocode {} after %s retries",unLocCode, retries));
                return Optional.empty();
            }
        };
    }

}

