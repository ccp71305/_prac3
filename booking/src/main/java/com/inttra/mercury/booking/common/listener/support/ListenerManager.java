package com.inttra.mercury.booking.common.listener.support;

import com.google.inject.Inject;
import com.inttra.mercury.booking.common.listener.Listener;
import io.dropwizard.lifecycle.Managed;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ListenerManager implements Managed {

    private final Listener sqsListener;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Inject
    public ListenerManager(Listener sqsListener) {
        this.sqsListener = sqsListener;
    }

    @Override
    public void start() throws Exception {
        executor.submit(sqsListener::startup);
    }

    @Override
    public void stop() throws Exception {
        sqsListener.shutdown();
        executor.shutdown();
    }
}
