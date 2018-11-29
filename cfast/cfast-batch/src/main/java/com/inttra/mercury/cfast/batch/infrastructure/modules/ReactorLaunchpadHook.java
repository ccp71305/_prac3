package com.inttra.mercury.cfast.batch.infrastructure.modules;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.cfast.batch.infrastructure.configs.CfastBatchApplicationConfig;
import com.inttra.atlantida.queue.QueueReactor;
import io.dropwizard.lifecycle.Managed;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Launches/stops reactor threads when jetty is ready.
 */
@Slf4j
public final class ReactorLaunchpadHook implements PostSetupHook<CfastBatchApplicationConfig> {
    private static final int N_THREADS = 2;

    @Override
    public void apply(CfastBatchApplicationConfig configuration, Environment environment, Injector injector) {
        QueueReactor fileReactor = injector.getInstance(Key.get(QueueReactor.class, Bindings.FileQueueReactor.class));
        QueueReactor dynamoReactor = injector.getInstance(Key.get(QueueReactor.class, Bindings.DynamoBackpressureReactor.class));

        environment.lifecycle().manage(new Managed() {
            @Override
            public void start() {
                ExecutorService executor = Executors.newFixedThreadPool(N_THREADS);
                executor.submit(fileReactor);
                executor.submit(dynamoReactor);
                log.info("Started sqs listeners.");
            }

            @Override
            public void stop() {
                fileReactor.shutdown();
                dynamoReactor.shutdown();
                log.info("Shut down sqs listeners.");
            }
        });
    }
}
