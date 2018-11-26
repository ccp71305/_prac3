package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.scac;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByScacClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipantNotFoundException;
import com.inttra.mercury.rates.commons.infrastructure.retryer.RetryerFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class RetryerNPByScacClient implements NetworkParticipantByScacClient {
    private static final String RETRYER_MESSAGE = "Cannot get NetworkParticipant by SCAC";

    private final NetworkParticipantByScacClient networkParticipantClient;
    private final Retryer<NetworkParticipant> retryer;

    @Inject
    public RetryerNPByScacClient(NetworkParticipantByScacClient networkParticipantClient,
                                 RetryerFactory retryerFactory) {
        this.networkParticipantClient = networkParticipantClient;
        retryer = retryerFactory.httpRetryer(RETRYER_MESSAGE,
                throwable -> throwable instanceof NetworkParticipantNotFoundException);
    }

    @Override
    public NetworkParticipant getNetworkParticipantByScac(String scac) throws NetworkParticipantNotFoundException {
        try {
            return retryer.call(() -> networkParticipantClient.getNetworkParticipantByScac(scac));
        } catch (ExecutionException | RetryException e) {
            log.error("Failed to get NetworkParticipant after several attempts", e);
            throw new NetworkParticipantNotFoundException(e.getMessage());
        }
    }
}
