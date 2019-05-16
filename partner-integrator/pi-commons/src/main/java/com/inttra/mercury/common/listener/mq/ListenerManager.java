package com.inttra.mercury.common.listener.mq;

import com.google.inject.Inject;
import io.dropwizard.lifecycle.Managed;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListenerManager implements Managed {

    private final List<Listener> listeners;
    private final ExecutorService executor;

    @Inject
    public ListenerManager(List<Listener> listeners) {
        this.listeners = listeners;
        executor = Executors.newFixedThreadPool(listeners.size());
    }

    @Override
    public void start() throws Exception {
        for (Listener listener : listeners) {
            executor.submit(listener::startup);
        }
    }

    @Override
    public void stop() throws Exception {
        for (Listener listener : listeners) {
            listener.shutdown();
        }
        executor.shutdown();
    }
}
