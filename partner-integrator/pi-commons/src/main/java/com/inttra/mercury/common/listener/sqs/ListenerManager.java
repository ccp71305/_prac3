package com.inttra.mercury.common.listener.sqs;

import com.google.inject.Inject;
import com.inttra.mercury.common.listener.mq.Listener;
import io.dropwizard.lifecycle.Managed;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListenerManager implements Managed {

    private final Listener listener;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Inject
    public ListenerManager(Listener listener) {
        this.listener = listener;
    }

    @Override
    public void start() throws Exception {
        executor.submit(listener::startup);
    }

    @Override
    public void stop() throws Exception {
        listener.shutdown();
        executor.shutdown();
    }
}
