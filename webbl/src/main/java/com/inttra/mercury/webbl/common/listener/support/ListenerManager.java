package com.inttra.mercury.webbl.common.listener.support;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.webbl.common.listener.InttraDBListener;
import com.inttra.mercury.webbl.common.listener.Listener;
import com.inttra.mercury.webbl.common.listener.NetworkDBListener;
import com.inttra.mercury.webbl.config.WebBLConfig;
import io.dropwizard.lifecycle.Managed;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ListenerManager implements Managed {
    private final Listener pdfInboundListener;
    private final Listener zipInboundListener;
    private final Listener dbListener;
    private final Listener oracleListener;
    private final ExecutorService pdfExecutor = Executors.newSingleThreadExecutor();
    private final ExecutorService zipExecutor = Executors.newSingleThreadExecutor();
    private final ScheduledExecutorService scheduledJobExecutor = Executors.newSingleThreadScheduledExecutor();
    private final ScheduledExecutorService oracleScheduledJobExecutor = Executors.newSingleThreadScheduledExecutor();
    private final WebBLConfig config;

    @Inject
    public ListenerManager(@Named("pdf") Listener pdfInboundListener, @Named("zip") Listener zipInboundListener, NetworkDBListener dbListener, InttraDBListener inttraDBListener, WebBLConfig config) {
        this.pdfInboundListener = pdfInboundListener;
        this.zipInboundListener = zipInboundListener;
        this.dbListener = dbListener;
        this.oracleListener = inttraDBListener;
        this.config = config;
    }

    @Override
    public void start() {
        pdfExecutor.submit(pdfInboundListener::startup);
        zipExecutor.submit(zipInboundListener::startup);
        scheduledJobExecutor.scheduleWithFixedDelay(dbListener::startup, 1, config.getRetryConfig().getRetryIntervalInMinutes(), TimeUnit.MINUTES);
        oracleScheduledJobExecutor.scheduleWithFixedDelay(oracleListener::startup, 1, 30, TimeUnit.MINUTES);
    }

    @Override
    public void stop() {
        pdfInboundListener.shutdown();
        pdfExecutor.shutdown();
        zipInboundListener.shutdown();
        zipExecutor.shutdown();
        dbListener.shutdown();
        scheduledJobExecutor.shutdown();
        oracleListener.shutdown();
        oracleScheduledJobExecutor.shutdown();
    }
}
