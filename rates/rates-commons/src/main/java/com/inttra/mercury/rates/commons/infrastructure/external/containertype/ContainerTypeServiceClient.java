package com.inttra.mercury.rates.commons.infrastructure.external.containertype;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.Token;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.rates.commons.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.commons.infrastructure.external.AuthClient;
import com.inttra.mercury.rest.ServiceLocator;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.List;
import java.util.Optional;

import static com.google.common.collect.Iterables.getFirst;

@Slf4j
@Singleton
public class ContainerTypeServiceClient implements ContainerTypeClient {
    private static final String SERVICE_NAME = "reference-data-service";
    private static final String CONTAINER_TYPE_PATH = "/network/containertype";

    private final Client jerseyClient;
    private final String referenceDataServiceUrl;
    private final AuthClient authClient;

    @Inject
    public ContainerTypeServiceClient(Client jerseyClient, final ServiceLocator serviceLocator, AuthClient authClient) {
        this.jerseyClient = jerseyClient;
        final ServiceDefinition serviceDefinition = serviceLocator.findService(SERVICE_NAME)
                .orElseThrow(() -> new RuntimeException("Cannot find service:" + SERVICE_NAME));
        this.referenceDataServiceUrl = serviceDefinition.getUri();
        this.authClient = authClient;
    }

    @Override
    public Optional<ContainerType> getContainerType(String code) {
        final Token token = authClient.getToken();
        final Invocation.Builder request = jerseyClient.target(referenceDataServiceUrl + CONTAINER_TYPE_PATH)
                .queryParam("typeCode", code)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        List<ContainerType> containerTypes = request.get(new GenericType<List<ContainerType>>() {
        });

        if (containerTypes != null && !containerTypes.isEmpty() && containerTypes.get(0) != null) {
            return Optional.of(containerTypes.get(0));
        }
        throw new ContainerTypeNotFoundException("Cannot get container type by code");
    }
}