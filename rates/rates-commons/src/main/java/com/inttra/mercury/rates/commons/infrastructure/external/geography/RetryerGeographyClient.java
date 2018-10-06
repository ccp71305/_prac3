package com.inttra.mercury.rates.commons.infrastructure.external.geography;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.GeographyClient;
import com.inttra.mercury.rates.commons.infrastructure.retryer.RetryerFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class RetryerGeographyClient implements GeographyClient {
    private static final String RETRYER_MESSAGE = "Cannot get geography";

    private final GeographyClient geographyClient;
    private final Retryer<Optional<Geography>> retryer = RetryerFactory.httpRetryer(RETRYER_MESSAGE);

    @Inject
    public RetryerGeographyClient(GeographyClient geographyClient) {
        this.geographyClient = geographyClient;
    }

    @Override
    public Optional<Geography> getByUnlocCode(String unlocCode) {
        try {
            return retryer.call(() -> geographyClient.getByUnlocCode(unlocCode));
        } catch (ExecutionException | RetryException e) {
            log.error("Failed to get geography after several attempts", e);
            throw new GeographyNotFoundException(e.getMessage());
        }
    }
}
