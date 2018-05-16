package com.inttra.mercury.cfast.dashboards.health;

import com.codahale.metrics.MetricRegistry;
import com.codahale.metrics.ScheduledReporter;
import com.codahale.metrics.Slf4jReporter;
import com.google.common.collect.ImmutableSet;
import io.dropwizard.lifecycle.Managed;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.concurrent.TimeUnit;

public class ConsoleStatusLogger implements Managed {
    private final ScheduledReporter reporter;
    private static Set<String> METRICS_NAMES_SET = ImmutableSet.of(
            "jvm.memory.heap.max",
            "jvm.memory.heap.usage",
            "reactor.processedEventsCount"
    );

    public ConsoleStatusLogger(MetricRegistry registry) {
        reporter = Slf4jReporter.forRegistry(registry)
                .withLoggingLevel(Slf4jReporter.LoggingLevel.INFO)
                .outputTo(LoggerFactory.getLogger("STATS"))
                .convertRatesTo(TimeUnit.SECONDS)
                .convertDurationsTo(TimeUnit.MILLISECONDS)
                .filter((name, metric) -> METRICS_NAMES_SET.contains(name))
                .build();
    }

    @Override
    public void start() {
        reporter.start(1, TimeUnit.MINUTES);
    }

    @Override
    public void stop() {
        reporter.stop();
    }
}
