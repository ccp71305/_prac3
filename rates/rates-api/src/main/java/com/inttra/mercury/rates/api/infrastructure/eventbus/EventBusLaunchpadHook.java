package com.inttra.mercury.rates.api.infrastructure.eventbus;

import com.google.common.eventbus.AsyncEventBus;
import com.google.inject.Injector;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.rates.api.application.events.ratessearched.RatesSearchedEventHandler;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.RatesApplicationConfig;
import io.dropwizard.lifecycle.Managed;
import io.dropwizard.setup.Environment;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EventBusLaunchpadHook implements PostSetupHook<RatesApplicationConfig> {
    @Override
    public void apply(RatesApplicationConfig ratesApplicationConfig, Environment environment, Injector injector) {
        environment.lifecycle().manage(new Managed() {
            private ExecutorService executorService;

            @Override
            public void start() {
                executorService = Executors.newSingleThreadExecutor();

                AsyncEventBusProvider asyncEventBusProvider = injector.getInstance(AsyncEventBusProvider.class);
                asyncEventBusProvider.setAsyncEventBus(new AsyncEventBus(executorService, new AsyncEventBusExceptionHandler()));

                EventBusFacade eventBusFacade = injector.getInstance(EventBusFacade.class);
                eventBusFacade.register(injector.getInstance(RatesSearchedEventHandler.class));
            }

            @Override
            public void stop() {
                if (executorService != null) {
                    executorService.shutdown();
                }
            }
        });
    }
}
