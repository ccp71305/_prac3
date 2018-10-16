package com.inttra.mercury.rates.batch.infrastructure.dropwizard;

import com.google.inject.Injector;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDummyWriterFactory;
import com.inttra.mercury.rates.commons.infrastructure.utils.CompositeRunnable;
import io.dropwizard.setup.Environment;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Launches periodic writes to DynamoDB tables such that auto-scaling will scale down again when there are no writes.
 * See https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/AutoScaling.html
 */
public final class DynamoDummyWriterLaunchpadHook implements PostSetupHook<RatesBatchApplicationConfig> {
    private static final String SCHEDULED_SERVICE_NAME = "DynamoDummyWriting";
    private static final int WRITE_PERIOD_IN_SECONDS = 60;
    private static final int INITIAL_DELAY_IN_SECONDS = 0;

    @Override
    public void apply(RatesBatchApplicationConfig configuration, Environment environment, Injector injector) {
        ScheduledExecutorService service = environment.lifecycle()
                .scheduledExecutorService(SCHEDULED_SERVICE_NAME)
                .build();

        Runnable dummyWritersRunnable = dummyWritersRunnable(injector);

        service.scheduleAtFixedRate(
                dummyWritersRunnable,
                INITIAL_DELAY_IN_SECONDS,
                WRITE_PERIOD_IN_SECONDS,
                TimeUnit.SECONDS);
    }

    private Runnable dummyWritersRunnable(Injector injector) {
        DynamoDummyWriterFactory dynamoDummyWriterFactory = injector.getInstance(DynamoDummyWriterFactory.class);
        return new CompositeRunnable(
                dynamoDummyWriterFactory.createRateDummyWriter(),
                dynamoDummyWriterFactory.createAddonDummyWriter()
        );
    }
}
