package com.inttra.mercury.oceanschedules.client.external.one.auth;

import com.inttra.mercury.oceanschedules.client.external.one.auth.model.OneToken;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.config.OneAuthServiceDefinition;
import com.inttra.mercury.oceanschedules.exception.CommonClientException;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.client.authentication.HttpAuthenticationFeature;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.HttpMethod;
import javax.ws.rs.client.Client;
import javax.ws.rs.client.Entity;
import javax.ws.rs.client.WebTarget;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Singleton
@Slf4j
public class OneAuthClient {
    private final OneAuthServiceDefinition definition;
    private final Client client;
    private OneToken token;
    private static final int retries = 2;


    @Inject
    public OneAuthClient(Client client,
                         OceanSchedulesConfig osConfig) {
        this.client = client;
        this.definition = osConfig.getOneAuthServiceDefinitions();
    }


    public OneToken getToken() {
        if (token == null || token.isInValid()) {
            token = newToken();
        }
        return token;
    }

    private OneToken newToken() {
        String url = definition.getTokenUrl();
        for (int i = 0; i < retries; i++) {
          try {
            HttpAuthenticationFeature feature = HttpAuthenticationFeature.basic(
                    definition.getBasicAuthUserName(),
                    definition.getBasicAuthPassword());
            client.register(feature);
            WebTarget target = client.target(url);

            Response response = target
                    .request()
                    .accept(MediaType.APPLICATION_JSON_TYPE)
                    .header("apikey", definition.getApiKey())
                    .post(Entity.json("{}"));

            if (200 == response.getStatus()) {
              token = response.readEntity(OneToken.class);
              log.info("{} request made to {} , with response of {}",
                  HttpMethod.POST,
                  target.getUri().toString(),
                  response.toString());
              return token;
            } else {
              log.error("{} request made to ONE Auth API is not successful with {} retry {}",
                  HttpMethod.POST,
                  response.getStatusInfo(),
                  i);
            }
          } catch (Exception e) {
            throw new CommonClientException("Unknown Error calling ONE Auth API.", e);
          }
        }
        throw new CommonClientException(String.format("Error calling ONE Auth API after %s retries.", retries));
    }
}
