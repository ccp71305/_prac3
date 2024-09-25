package com.inttra.mercury.oceanschedules.client.timezone.auth;

import com.inttra.mercury.oceanschedules.client.timezone.auth.model.Token;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.TimezoneAuthServiceDefinition;
import com.inttra.mercury.oceanschedules.config.TimezoneServiceDefinition;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;

/**
 * Retrieve and save access tokens for e2open's Timezone service
 */
@Singleton
@Slf4j
public class TimezoneAuthClient {
    private final static String GRANT_TYPE = "grant_type";
    private final static String CLIENT_CREDENTIALS = "client_credentials";
    private final static String CLIENT_ID = "client_id";
    private final static String CLIENT_SECRET = "client_secret";
    private static final int retries = 2;
    private final TimezoneServiceDefinition definition;
    private final Client client;
    private Token token;

    @Inject
    public TimezoneAuthClient(Client client, OceanSchedulesConfig osConfig) {
        this.client = client;
        this.definition = osConfig.getTimezoneServiceDefinitions();
        this.token = null;
    }

    public Token getToken() {
        if (null == token || token.isInvalid()) {
            token = newToken();
        }
        return token;
    }

    private Token newToken() {
        for (int i = 0; i < retries; i++) {
            try {
                WebTarget target = client.target(definition.getTimezoneAuthuri());
                MultivaluedMap<String, String> form = new MultivaluedHashMap<>();
                form.add(GRANT_TYPE, CLIENT_CREDENTIALS);
                form.add(CLIENT_ID, definition.getClientId());
                form.add(CLIENT_SECRET, definition.getClientSecret());
                Response response = target.request()
                        .post(Entity.form(form));

                if (200 == response.getStatus()) {
                    token = response.readEntity(Token.class);
                    token.setExpirationDateTime(Instant.now().plusSeconds((token.getExpiresIn() - 300) > 0 ? token.getExpiresIn() - 300 : token.getExpiresIn()));
                    log.info("{} request made to {} , with response of {}", HttpMethod.POST, target.getUri().toString(), response.toString());
                    return token;
                } else {
                    token = null;
                    log.error("{} request made to Timezone Auth API {} is not successful with {} retry {}", HttpMethod.POST, target.getUri().toString(), response.getStatusInfo(), i);
                    response.close();
                }

            } catch (Exception e) {
                throw new CommonClientException("Unknown Error calling Timezone Auth API", e);
            }
        }
        throw new CommonClientException(String.format("Error calling Timezone Auth API after %s retries.", retries));
    }
}
