package com.inttra.mercury.rates.api.infrastructure.eventbus;

import com.google.common.eventbus.AsyncEventBus;
import com.google.common.eventbus.EventBus;
import com.google.inject.AbstractModule;

public class EventBusModule extends AbstractModule {
    @Override
    protected void configure() {
        bind(EventBus.class).toInstance(new EventBus(new EventBusExceptionHandler()));

        bind(AsyncEventBusProvider.class).asEagerSingleton();
        bind(AsyncEventBus.class).toProvider(AsyncEventBusProvider.class);
    }
}
