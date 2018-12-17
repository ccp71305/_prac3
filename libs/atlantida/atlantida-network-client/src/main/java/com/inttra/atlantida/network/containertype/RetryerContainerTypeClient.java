package com.inttra.atlantida.network.containertype;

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
public class RetryerContainerTypeClient implements ContainerTypeClient {
    private static final String RETRYER_MESSAGE = "Cannot get containerType";

    private final ContainerTypeClient containerTypeClient;
    private final Retryer<ContainerType> retryer;

    @Inject
    public RetryerContainerTypeClient(@Bindings.Raw ContainerTypeClient containerTypeClient, RetryerFactory retryerFactory) {
        this.containerTypeClient = containerTypeClient;
        retryer = retryerFactory.httpRetryer(RETRYER_MESSAGE,
                throwable -> throwable instanceof ContainerTypeNotFoundException);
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
