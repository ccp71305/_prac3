package com.inttra.mercury.aw.uploads.infrastructure.reactor;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.aw.uploads.application.status.StatusCheckScheduler;
import com.inttra.mercury.aw.uploads.application.status.UpdateStatusCommand;
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.AwUploadsApplicationConfiguration;
import io.dropwizard.lifecycle.Managed;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
public class ReactorLaunchpadHook implements PostSetupHook<AwUploadsApplicationConfiguration> {
    private static final int NUMBER_OF_THREADS = 1;

    @Override
    public void apply(AwUploadsApplicationConfiguration configuration, Environment environment, Injector injector) {
        Reactor<UpdateStatusCommand> reactor = injector.getInstance(Key.get(new TypeLiteral<Reactor<UpdateStatusCommand>>() {
        }));
        StatusCheckScheduler statusCheckScheduler = injector.getInstance(StatusCheckScheduler.class);

        environment.lifecycle().manage(new Managed() {
            @Override
            public void start() {
                ExecutorService executor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);
                executor.submit(reactor);
                log.info("Started reactor.");

                statusCheckScheduler.startAsync().awaitRunning();
                log.info("Started status check scheduler");
            }

            @Override
            public void stop() {
                reactor.shutdown();
                log.info("Stopped reactor.");

                statusCheckScheduler.stopAsync().awaitTerminated();
                log.info("Stopped status check scheduler");
            }
        });
    }
}
