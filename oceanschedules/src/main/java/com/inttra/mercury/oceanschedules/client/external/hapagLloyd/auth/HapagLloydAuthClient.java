package com.inttra.mercury.oceanschedules.client.external.hapagLloyd.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.inject.Inject;
import com.inttra.mercury.oceanschedules.client.external.hapagLloyd.auth.model.HapagLloydAuthRequest;
import com.inttra.mercury.oceanschedules.client.external.hapagLloyd.auth.model.HapagLloydToken;
import com.inttra.mercury.oceanschedules.config.HapagLloydAuthServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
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

import static jakarta.ws.rs.core.MediaType.APPLICATION_JSON;

@Singleton
@Slf4j
public class HapagLloydAuthClient {
    private HapagLloydToken token;
    private HapagLloydAuthServiceDefinition definition;
    private Client client;
    private final ObjectMapper mapper = new ObjectMapper();
    private static final int retries = 2;
    private static final String CLIENTID = "x-ibm-client-id";
    private static final String CLIENTSECRET = "x-ibm-client-secret";


    @Inject
    public HapagLloydAuthClient(Client client, OceanSchedulesConfig osConfig) {
        this.definition = osConfig.getHapagLloydAuthServiceDefinitions();
        this.client = client;
        this.token = null;
    }

    public synchronized HapagLloydToken getToken() {
        if (null == token || token.isInvalid()) {
            token = newToken();
        }
        return token;
    }

    public HapagLloydToken newToken() {
        for (int i = 0; i < retries; i++) {
            try {
                WebTarget target = client.target(definition.getTokenUrl());

                MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
                headers.add(CLIENTID, definition.getClientId());
                headers.add(CLIENTSECRET, definition.getClientSecret());

                HapagLloydAuthRequest hapagLloydRequest = new HapagLloydAuthRequest();
                hapagLloydRequest.setUserId(definition.getUserId());
                hapagLloydRequest.setPassword(definition.getPassword());
                hapagLloydRequest.setOrgUnit(definition.getOrgUnit());

                JsonNode HLAuthPayload = mapper.valueToTree(hapagLloydRequest);

                Response response = target.request().headers(headers).post(Entity.entity(HLAuthPayload, APPLICATION_JSON), Response.class);
                if (200 == response.getStatus()) {
                    token = response.readEntity(HapagLloydToken.class);
                    token.setExpirationDateTime(Instant.now().plusSeconds(1800));
                    log.info("{} request made to {} , with response of {}", HttpMethod.POST, target.getUri().toString(), response.toString());
                    return token;
                } else {
                    token = null;
                    log.error("{} request made to HAPAGlLOYD Auth API is not successful with {} retry {}", HttpMethod.POST, response.getStatusInfo(), i);
                    response.close();
                }
            } catch (Exception e) {
                throw new CommonClientException("Unknown Error calling HapagLloyd Auth API", e);
            }
        }
        throw new CommonClientException(String.format("Error calling Hapag Lloyd Auth API after %s retries.", retries));
    }
}
