package com.inttra.atlantida.network.networkparticipant.companyid;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.participant.NetworkParticipant;
import com.inttra.atlantida.network.participant.NetworkParticipantByCompanyIdClient;
import com.inttra.atlantida.network.participant.NetworkParticipantNotFoundException;
import com.inttra.atlantida.network.retry.RetryerFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class RetryerNPByCompanyIdClient implements NetworkParticipantByCompanyIdClient {
    private static final String RETRYER_MESSAGE = "Cannot get NetworkParticipant by inttraCompanyId";

    private final NetworkParticipantByCompanyIdClient networkParticipantClient;
    private final Retryer<NetworkParticipant> retryer;

    @Inject
    public RetryerNPByCompanyIdClient(@Bindings.Raw NetworkParticipantByCompanyIdClient networkParticipantClient,
                                      RetryerFactory retryerFactory) {
        this.networkParticipantClient = networkParticipantClient;
        retryer = retryerFactory.httpRetryer(RETRYER_MESSAGE,
                throwable -> throwable instanceof NetworkParticipantNotFoundException);
    }

    @Override
    public NetworkParticipant getNetworkParticipantByInttraCompanyId(Integer inttraCompanyId) throws NetworkParticipantNotFoundException {
        try {
            return retryer.call(() -> networkParticipantClient.getNetworkParticipantByInttraCompanyId(inttraCompanyId));
        } catch (ExecutionException | RetryException e) {
            log.error("Failed to get NetworkParticipant after several attempts", e);
            throw new NetworkParticipantNotFoundException(e.getMessage());
        }
    }
}
