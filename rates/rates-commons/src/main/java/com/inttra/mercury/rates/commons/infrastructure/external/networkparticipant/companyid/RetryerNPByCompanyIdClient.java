package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.companyid;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipantNotFoundException;
import com.inttra.mercury.rates.commons.infrastructure.retryer.RetryerFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class RetryerNPByCompanyIdClient implements NetworkParticipantByCompanyIdClient {
    private static final String RETRYER_MESSAGE = "Cannot get NetworkParticipant by inttraCompanyId";

    private final NetworkParticipantByCompanyIdClient networkParticipantClient;
    private final Retryer<NetworkParticipant> retryer;

    @Inject
    public RetryerNPByCompanyIdClient(NetworkParticipantByCompanyIdClient networkParticipantClient,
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
