package com.inttra.mercury.rates.api.infrastructure.dropwizard;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.rates.api.infrastructure.queue.Bindings;
import com.inttra.mercury.rates.api.infrastructure.queue.QueueReactor;
import io.dropwizard.lifecycle.Managed;
import io.dropwizard.setup.Environment;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Launches/stops reactor threads when jetty is ready.
 */
public final class ReactorLaunchpadHook implements PostSetupHook<RatesApplicationConfig> {
    private static final int N_THREADS = 2;

    @Override
    public void apply(RatesApplicationConfig configuration, Environment environment, Injector injector) {
        if (configuration.isEnableIngestion()) {
            QueueReactor fileReactor = injector.getInstance(Key.get(QueueReactor.class, Bindings.FileQueueReactor.class));
            QueueReactor dynamoReactor = injector.getInstance(Key.get(QueueReactor.class, Bindings.DynamoBackpressureReactor.class));

            environment.lifecycle().manage(new Managed() {
                @Override
                public void start() {
                    ExecutorService executor = Executors.newFixedThreadPool(N_THREADS);
                    executor.submit(fileReactor);
                    executor.submit(dynamoReactor);
                }

                @Override
                public void stop() {
                    fileReactor.shutdown();
                    dynamoReactor.shutdown();
                }
            });
        }
    }
}
