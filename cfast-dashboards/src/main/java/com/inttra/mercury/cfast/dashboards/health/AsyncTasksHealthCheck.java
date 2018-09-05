package com.inttra.mercury.cfast.dashboards.health;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Inject;
import com.google.inject.Provider;
import com.inttra.mercury.cfast.dashboards.core.StreamingStarter;

import java.util.List;
import java.util.concurrent.Future;

public class AsyncTasksHealthCheck extends HealthCheck {
    private final Provider<StreamingStarter> streamingStarterProvider;

    @Inject
    public AsyncTasksHealthCheck(Provider<StreamingStarter> streamingStarterProvider) {
        this.streamingStarterProvider = streamingStarterProvider;
    }

    @Override
    protected Result check() {
        final StreamingStarter streamingStarter = streamingStarterProvider.get();
        final List<Future> asyncProcesses = streamingStarter.getAsyncProcesses();
        if (asyncProcesses.isEmpty()) {
            return Result.unhealthy("Workers have not been started.");
        }
        if (asyncProcesses.stream().anyMatch(Future::isCancelled)) {
            return Result.unhealthy("Some workers were cancelled.");
        }
        if (asyncProcesses.stream().anyMatch(Future::isDone)) {
            return Result.unhealthy("Some workers were stopped.");
        }
        return Result.healthy();
    }
}
