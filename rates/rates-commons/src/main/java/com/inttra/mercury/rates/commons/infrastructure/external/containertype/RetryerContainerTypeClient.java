package com.inttra.mercury.rates.commons.infrastructure.external.containertype;

import com.github.rholder.retry.RetryException;
import com.github.rholder.retry.Retryer;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.commons.infrastructure.ContainerTypeClient;
import com.inttra.mercury.rates.commons.infrastructure.retryer.RetryerFactory;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutionException;

@Slf4j
@Singleton
public class RetryerContainerTypeClient implements ContainerTypeClient {
    private static final String RETRYER_MESSAGE = "Cannot get containerType";

    private final ContainerTypeClient containerTypeClient;
    private final Retryer<ContainerType> retryer = RetryerFactory.httpRetryer(RETRYER_MESSAGE);

    @Inject
    public RetryerContainerTypeClient(ContainerTypeClient containerTypeClient) {
        this.containerTypeClient = containerTypeClient;
    }

    @Override
    public ContainerType getContainerType(String code) throws ContainerTypeNotFoundException {
        try {
            return retryer.call(() -> containerTypeClient.getContainerType(code));
        } catch (ExecutionException | RetryException e) {
            log.error("Failed to get containerType after several attempts", e);
            throw new ContainerTypeNotFoundException(e.getMessage());
        }
    }
}
