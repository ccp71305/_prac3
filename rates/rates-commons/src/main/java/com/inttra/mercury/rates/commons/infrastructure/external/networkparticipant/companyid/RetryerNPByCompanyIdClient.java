package com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.companyid;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.NetworkParticipantByCompanyIdClient;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import com.inttra.mercury.rates.commons.infrastructure.retryer.RetryerFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class RetryerNPByCompanyIdClient implements NetworkParticipantByCompanyIdClient {
    private static final String RETRYER_MESSAGE = "Cannot get NetworkParticipant by inttraCompanyId";

    private final NetworkParticipantByCompanyIdClient networkParticipantClient;
    private final Retryer<Optional<NetworkParticipant>> retryer = RetryerFactory.httpRetryer(RETRYER_MESSAGE);

    @Inject
    public RetryerNPByCompanyIdClient(NetworkParticipantByCompanyIdClient networkParticipantClient) {
        this.networkParticipantClient = networkParticipantClient;
    }

    @Override
    public Optional<NetworkParticipant> getNetworkParticipantByInttraCompanyId(Integer inttraCompanyId) {
        try {
            return retryer.call(() -> networkParticipantClient.getNetworkParticipantByInttraCompanyId(inttraCompanyId));
        } catch (ExecutionException | RetryException e) {
            log.error("Failed to get NetworkParticipant after several attempts", e);
            throw new RuntimeException(e);
        }
    }
}
