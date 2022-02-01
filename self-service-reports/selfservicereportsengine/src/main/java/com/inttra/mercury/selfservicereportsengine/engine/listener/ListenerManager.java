package com.inttra.mercury.selfservicereportsengine.engine.listener;

import com.google.inject.Inject;
import com.inttra.mercury.listener.Listener;
import io.dropwizard.lifecycle.Managed;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ListenerManager implements Managed {

    private final Listener listener;
    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private final int delayInSeconds;

    @Inject
    public ListenerManager(Listener listener, int delayInSeconds) {
        this.listener = listener;
        this.delayInSeconds = delayInSeconds;
    }

    @Override
    public void start() throws Exception {
        executor.scheduleWithFixedDelay(listener::startup, 0, delayInSeconds, TimeUnit.SECONDS);
    }

    @Override
    public void stop() throws Exception {
        listener.shutdown();
        executor.shutdown();
    }
}
