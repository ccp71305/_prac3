package com.inttra.atlantida.network.geography;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.network.Bindings;
import com.inttra.atlantida.network.retry.RetryerFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class RetryerGeographyClient implements GeographyClient {
    private static final String RETRYER_MESSAGE = "Cannot get geography";

    private final GeographyClient geographyClient;
    private final Retryer<Geography> retryer;

    @Inject
    public RetryerGeographyClient(@Bindings.Raw GeographyClient geographyClient, RetryerFactory retryerFactory) {
        this.geographyClient = geographyClient;
        retryer = retryerFactory.httpRetryer(RETRYER_MESSAGE,
                throwable -> throwable instanceof GeographyNotFoundException);
    }

    @Override
    public Geography getByUnloCode(String unloCode) throws GeographyNotFoundException {
        try {
            return retryer.call(() -> geographyClient.getByUnloCode(unloCode));
        } catch (ExecutionException | RetryException e) {
            log.error("Failed to get geography after several attempts", e);
            throw new GeographyNotFoundException(e.getMessage());
        }
    }
}
