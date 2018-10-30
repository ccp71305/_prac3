package com.inttra.mercury.rates.batch.infrastructure.dropwizard;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Injector;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.rates.batch.infrastructure.utils.PeriodicRunnableWithJitter;
import com.inttra.mercury.rates.commons.domain.model.CanonicalAddon;
import com.inttra.mercury.rates.commons.domain.model.CanonicalRate;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDummyWriter;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDummyWriterFactory;
import com.inttra.mercury.rates.commons.infrastructure.utils.CompositeRunnable;
import com.inttra.mercury.rates.commons.infrastructure.utils.ExceptionSwallowingRunnable;
import io.dropwizard.setup.Environment;

import java.time.LocalDateTime;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Launches periodic writes to DynamoDB tables such that auto-scaling will scale down again when there are no writes.
 * See https://docs.aws.amazon.com/amazondynamodb/latest/developerguide/AutoScaling.html
 */
public final class DynamoDummyWriterLaunchpadHook implements PostSetupHook<RatesBatchApplicationConfig> {
    private static final String SCHEDULED_SERVICE_NAME = "DynamoDummyWriting";
    private static final int WRITE_PERIOD_IN_SECONDS = 60;
    private static final int MAX_JITTER_IN_SECONDS = 10;

    @Override
    public void apply(RatesBatchApplicationConfig configuration, Environment environment, Injector injector) {
        ScheduledExecutorService service = environment.lifecycle()
                .scheduledExecutorService(SCHEDULED_SERVICE_NAME)
                .build();

        Runnable dummyWritersRunnable = dummyWritersRunnable(injector, environment);

        PeriodicRunnableWithJitter periodicRunnableWithJitter = new PeriodicRunnableWithJitter(
                service, dummyWritersRunnable, WRITE_PERIOD_IN_SECONDS, MAX_JITTER_IN_SECONDS);
        periodicRunnableWithJitter.schedule();
    }

    private Runnable dummyWritersRunnable(Injector injector, Environment environment) {
        DynamoDummyWriterFactory dynamoDummyWriterFactory = injector.getInstance(DynamoDummyWriterFactory.class);

        DynamoDummyWriter<CanonicalRate> rateDummyWriter = dynamoDummyWriterFactory.createRateDummyWriter();
        environment.healthChecks().register("RateDummyWriter", healthCheck(rateDummyWriter));

        DynamoDummyWriter<CanonicalAddon> addonDummyWriter = dynamoDummyWriterFactory.createAddonDummyWriter();
        environment.healthChecks().register("AddonDummyWriter", healthCheck(addonDummyWriter));

        return new CompositeRunnable(
                new ExceptionSwallowingRunnable(rateDummyWriter),
                new ExceptionSwallowingRunnable(addonDummyWriter)
        );
    }

    private <T> HealthCheck healthCheck(DynamoDummyWriter<T> dynamoDummyWriter) {
        return new HealthCheck() {
            @Override
            protected Result check() {
                try {
                    LocalDateTime lastSuccessfulWriteTime = dynamoDummyWriter.getLastSuccessfulWriteTime();
                    return Result.builder()
                            .withDetail("lastSuccessfulWriteTime", lastSuccessfulWriteTime.toString())
                            .healthy()
                            .build();
                } catch (Exception ex) {
                    return Result.unhealthy(ex);
                }
            }
        };
    }
}
