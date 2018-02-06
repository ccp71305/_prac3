package com.inttra.mercury.oceanschedules.process.commons.listener.support;

import com.inttra.mercury.oceanschedules.process.commons.listener.Listener;
import io.dropwizard.lifecycle.Managed;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListenerManager implements Managed {

    private final Listener sqsListener;

    public ListenerManager(Listener sqsListener) {
        this.sqsListener = sqsListener;
    }

    @Override
    public void start() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(1);
        executor.submit(sqsListener::startup);
    }

    @Override
    public void stop() throws Exception {
        sqsListener.shutdown();
    }
}
