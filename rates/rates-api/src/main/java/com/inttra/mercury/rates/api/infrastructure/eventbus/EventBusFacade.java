package com.inttra.mercury.rates.api.infrastructure.eventbus;

import com.google.common.eventbus.AsyncEventBus;
import com.google.common.eventbus.EventBus;
import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;

@Singleton
public class EventBusFacade {
    private final EventBus eventBus;
    private final Provider<AsyncEventBus> asyncEventBusProvider;

    @Inject
    EventBusFacade(EventBus eventBus, Provider<AsyncEventBus> asyncEventBusProvider) {
        this.eventBus = eventBus;
        this.asyncEventBusProvider = asyncEventBusProvider;
    }

    public void register(Object subscriber) {
        eventBus.register(subscriber);
        asyncEventBusProvider.get().register(subscriber);
    }

    public void post(Object event) {
        eventBus.post(event);
    }

    public void postAsync(Object event) {
        asyncEventBusProvider.get().post(event);
    }
}
