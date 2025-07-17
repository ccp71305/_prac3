package com.inttra.mercury.oceanschedules.collector.client.external.evergreen;

import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorConfig;
import com.inttra.mercury.oceanschedules.process.common.model.external.evergreen.EvergreenAccessToken;
import com.inttra.mercury.oceanschedules.collector.config.EvergreenAuthServiceDefinition;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

@Singleton
@Slf4j
public class EvergreenAuthClient {
    private EvergreenAuthServiceDefinition definition;
    private Client client;
    private EvergreenAccessToken token;
    private static final String SCOPE = "scope";
    private static final String GRANT_TYPE = "grant_type";
    private static final String AUTHORIZATION = "Authorization";

    private static final int retries = 2;

    @Inject
    public EvergreenAuthClient(Client client, OceanSchedulesCollectorConfig collectorConfig) {
        this.client = client;
        this.definition = collectorConfig.getExternalServiceDefinition().getEvergreenAuthServiceDefinition();
        this.token = null;
    }

    public synchronized EvergreenAccessToken getToken() {
        if (null == token || token.isInValid()) {
            token = newToken();
        }
        return token;
    }

    private EvergreenAccessToken newToken() {
        String url = definition.getTokenUrl();
        for (int i = 0; i < retries; i++) {
            try {
                WebTarget target = client.target(definition.getTokenUrl());

                Response response = target.request().header("Authorization", "Basic " + definition.getAuthorization())
                        .post(Entity.json(null));

                if (200 == response.getStatus()) {
                    token = response.readEntity(EvergreenAccessToken.class);
                    token.setExpirationDateTime(Instant.now().plusSeconds((token.getExpiresIn() - 10) > 0 ? token.getExpiresIn() - 10 : token.getExpiresIn()));
                    log.info("{} request made to {} , with response of {}", HttpMethod.POST, target.getUri().toString(), response.toString());
                    return token;
                } else {
                    log.error("{} request made to Evergreen Auth API is not successful with {} retry {}", HttpMethod.POST, response.getStatusInfo(), i);
                    response.close();
                }
            } catch (Exception e) {
                throw new RuntimeException("Unknown Error calling Evergreen Auth API.", e);
            }
        }
        throw new RuntimeException(String.format("Error calling Evergreen Auth API after %s retries.", retries));
    }

}
