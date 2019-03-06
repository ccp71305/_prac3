package com.inttra.mercury.rates.api.infrastructure.eventbus;

import com.google.common.eventbus.AsyncEventBus;
import com.google.inject.Provider;
import com.google.inject.ProvisionException;

public class AsyncEventBusProvider implements Provider<AsyncEventBus> {
    private static final String PROVISION_ERROR_MESSAGE = "AsyncEventBus was not set before first use";

    private AsyncEventBus asyncEventBus;

    @Override
    public AsyncEventBus get() {
        if (asyncEventBus == null) {
            throw new ProvisionException(PROVISION_ERROR_MESSAGE);
        }
        return asyncEventBus;
    }

    public void setAsyncEventBus(AsyncEventBus asyncEventBus) {
        this.asyncEventBus = asyncEventBus;
    }
}
