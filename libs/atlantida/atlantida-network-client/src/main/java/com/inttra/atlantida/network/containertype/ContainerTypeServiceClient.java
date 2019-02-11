package com.inttra.atlantida.network.containertype;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AccessToken;
import com.inttra.atlantida.network.auth.AuthClient;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Slf4j
@Singleton
public class ContainerTypeServiceClient implements ContainerTypeClient {
    private static final String CONTAINER_TYPE_PATH = "/network/containertype";

    private final Client jerseyClient;
    private final AuthClient authClient;
    private final NetworkServiceConfig networkServiceConfig;

    @Inject
    public ContainerTypeServiceClient(Client jerseyClient,
                                      AuthClient authClient,
                                      NetworkServiceConfig networkServiceConfig) {
        this.jerseyClient = jerseyClient;
        this.authClient = authClient;
        this.networkServiceConfig = networkServiceConfig;
    }

    @Override
    public ContainerType getContainerType(String code) throws ContainerTypeNotFoundException {
        final AccessToken token = authClient.requestToken();
        final Invocation.Builder request = jerseyClient.target(networkServiceConfig.getUri())
                .path(CONTAINER_TYPE_PATH)
                .queryParam("typeCode", code)
                .request(MediaType.APPLICATION_JSON_TYPE)
                .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());

        List<SimpleContainerType> containerTypes = request.get(new GenericType<List<SimpleContainerType>>() {
        });

        if (containerTypes != null && !containerTypes.isEmpty() && containerTypes.get(0) != null) {
            return containerTypes.get(0);
        }
        throw new ContainerTypeNotFoundException("Cannot get container type by code: " + code);
    }
}