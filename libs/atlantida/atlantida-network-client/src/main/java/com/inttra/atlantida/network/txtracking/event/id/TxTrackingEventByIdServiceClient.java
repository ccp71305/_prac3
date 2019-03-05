package com.inttra.atlantida.network.txtracking.event.id;

import com.google.inject.Inject;
import com.inttra.atlantida.network.NetworkServiceConfig;
import com.inttra.atlantida.network.auth.AccessToken;
import com.inttra.atlantida.network.auth.AuthClient;
import com.inttra.atlantida.network.txtracking.TxTrackingEvent;
import com.inttra.atlantida.network.txtracking.TxTrackingEventByIdClient;
import com.inttra.atlantida.network.txtracking.TxTrackingEventNotFoundException;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.client.Client;
import javax.ws.rs.client.Invocation;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import java.util.Optional;

public class TxTrackingEventByIdServiceClient implements TxTrackingEventByIdClient {
    private static final String EVENT_BY_ID_PATH = "/network/utility/tx-tracking/event/{eventId}";
    private static final String ERROR_MESSAGE = "Cannot retrieve any transaction tracking event by id";

    private final Client jerseyClient;
    private final AuthClient authClient;
    private final NetworkServiceConfig networkServiceConfig;

    @Inject
    public TxTrackingEventByIdServiceClient(Client jerseyClient,
                                            AuthClient authClient,
                                            NetworkServiceConfig networkServiceConfig) {
        this.authClient = authClient;
        this.jerseyClient = jerseyClient;
        this.networkServiceConfig = networkServiceConfig;
    }

    @Override
    public TxTrackingEvent eventById(String eventId) throws TxTrackingEventNotFoundException {
        final AccessToken token = authClient.requestToken();

            final Invocation.Builder eventIdRequest = jerseyClient.target(networkServiceConfig.getUri())
                    .path(EVENT_BY_ID_PATH)
                    .resolveTemplate("eventId", eventId)
                    .request(MediaType.APPLICATION_JSON_TYPE)
                    .header(HttpHeaders.AUTHORIZATION, token.getTokenType() + " " + token.getAccessToken());
            EventByIdResponse eventByIdResponse = eventIdRequest.get(EventByIdResponse.class);

        return Optional.ofNullable(eventByIdResponse)
                .map(EventByIdResponse::getEvent)
                .orElseThrow(() -> new TxTrackingEventNotFoundException(ERROR_MESSAGE));
    }
}
