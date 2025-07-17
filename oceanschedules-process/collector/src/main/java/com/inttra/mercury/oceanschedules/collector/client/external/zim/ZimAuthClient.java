package com.inttra.mercury.oceanschedules.collector.client.external.zim;


import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorConfig;
import com.inttra.mercury.oceanschedules.collector.config.ZimAuthServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.model.external.zim.ZimToken;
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

@Singleton
@Slf4j
public class ZimAuthClient {
    private ZimAuthServiceDefinition definition;
    private  Client client;
    private ZimToken token;
    private static final String SCOPE = "scope";
    private static final String GRANT_TYPE = "grant_type";
    private static final String CLIENT_ID = "client_id";
    private static final String CLIENT_SECRET = "client_secret";

    private static final int retries = 2;

    @Inject
    public ZimAuthClient(Client client, OceanSchedulesCollectorConfig  collectorConfig) {
        this.client = client;
        this.definition = collectorConfig.getExternalServiceDefinition().getZimAuthServiceDefinition();
        this.token = null;
    }

    public synchronized ZimToken getToken() {
        if (null == token || token.isInValid()) {
            token = newToken();
        }
        return token;
    }
    private  ZimToken newToken(){
        String url = definition.getTokenUrl();
        for(int i = 0; i < retries; i++) {
            try {
                WebTarget target = client.target(definition.getTokenUrl());

                MultivaluedMap<String, String> form = new MultivaluedHashMap<>();
                form.add(SCOPE, definition.getScope());
                form.add(GRANT_TYPE, definition.getGrantType());
                form.add(CLIENT_ID, definition.getClientId());
                form.add(CLIENT_SECRET, definition.getClientSecret());

                Response response = target.request()
                        .post(Entity.form(form));

                if (200 == response.getStatus()) {
                    token = response.readEntity(ZimToken.class);
                    token.setExpirationDateTime(Instant.now().plusSeconds((token.getExpiresIn()-300)>0?token.getExpiresIn()-300:token.getExpiresIn()));
                    log.info("{} request made to {} , with response of {}", HttpMethod.POST, target.getUri().toString(), response.toString());
                    return token;
                } else {
                    log.error("{} request made to ZIM Auth API is not successful with {} retry {}", HttpMethod.POST, response.getStatusInfo(), i);
                    response.close();
                }
            } catch (Exception e) {
                throw new RuntimeException("Unknown Error calling MSC Auth API.", e);
            }
        }
        throw new RuntimeException(String.format("Error calling ZIM Auth API after %s retries.", retries));
    }
}
