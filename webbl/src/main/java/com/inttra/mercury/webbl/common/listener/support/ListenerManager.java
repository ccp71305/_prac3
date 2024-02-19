package com.inttra.mercury.webbl.common.listener.support;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.webbl.common.listener.Listener;
import io.dropwizard.lifecycle.Managed;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListenerManager implements Managed {
    private final Listener pdfInboundListener;

    private final Listener zipInboundListener;
    private final ExecutorService pdfExecutor = Executors.newSingleThreadExecutor();

    private final ExecutorService zipExecutor = Executors.newSingleThreadExecutor();

    @Inject
    public ListenerManager(@Named("pdf") Listener pdfInboundListener, @Named("zip") Listener zipInboundListener) {
        this.pdfInboundListener = pdfInboundListener;
        this.zipInboundListener = zipInboundListener;
    }

    @Override
    public void start() {
        pdfExecutor.submit(pdfInboundListener::startup);
        zipExecutor.submit(zipInboundListener::startup);
    }

    @Override
    public void stop() {
        pdfInboundListener.shutdown();
        pdfExecutor.shutdown();
        zipInboundListener.shutdown();
        zipExecutor.shutdown();
    }
}
