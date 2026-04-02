package com.inttra.mercury.webbl.config;

import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.util.component.LifeCycle;
import org.eclipse.jetty.util.component.LifeCycle.Listener;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;

@Slf4j
public class WebBLLifecycleListener implements Listener {

    private final Environment environment;
    private final ExecutorService outboundExecutorService;
    private final ExecutorService pdfProcessorExecutorService;
    private final ExecutorService zipProcessorExecutorService;
    private final Queue outboundWorkQueue;
    private final Queue pdfProcessorWorkQueue;
    private final Queue zipProcessorWorkQueue;

    public WebBLLifecycleListener(Environment environment,
                                  ExecutorService outboundExecutorService,
                                  Queue outboundWorkQueue,
                                  ExecutorService zipProcessorExecutorService,
                                  Queue zipProcessorWorkQueue,
                                  ExecutorService pdfProcessorExecutorService,
                                  Queue pdfProcessorWorkQueue) {
        this.environment = environment;
        this.outboundExecutorService = outboundExecutorService;
        this.zipProcessorExecutorService = zipProcessorExecutorService;
        this.outboundWorkQueue = outboundWorkQueue;
        this.pdfProcessorExecutorService = pdfProcessorExecutorService;
        this.pdfProcessorWorkQueue = pdfProcessorWorkQueue;
        this.zipProcessorWorkQueue = zipProcessorWorkQueue;
    }

    @Override
    public void lifeCycleStarting(LifeCycle event) {
        log.info("WebBL life cycle starting");
    }

    @Override
    public void lifeCycleStarted(LifeCycle event) {
        List<LifeCycle> l = environment.lifecycle().getManagedObjects();
        l.forEach(e -> log.info("{} is started: {}", e, e.isStarted()));
        log.info("WebBL life cycle started");
    }

    @Override
    public void lifeCycleFailure(LifeCycle event, Throwable cause) {
        log.error("WebBL life cycle failure", cause);
    }

    @Override
    public void lifeCycleStopping(LifeCycle event) {
        log.info("WebBL life cycle stopping");
    }

    @Override
    public void lifeCycleStopped(LifeCycle event) {
        List<LifeCycle> l = environment.lifecycle().getManagedObjects();
        l.forEach(e -> log.info("{} is stopped: {}", e, e.isStopped()));
        int outboundQueueSize = outboundWorkQueue == null ? 0 : outboundWorkQueue.size();
        if (outboundExecutorService.isTerminated()) {
            log.info("Outbound queue size {}", outboundQueueSize);
            log.info("Outbound executor service is terminated successfully");
        } else {
            log.error("Outbound queue size {}", outboundQueueSize);
            log.error("Outbound executor service shut down is not completed");
        }

        int processorQueueSize = pdfProcessorWorkQueue == null ? 0 : pdfProcessorWorkQueue.size();
        if (pdfProcessorExecutorService.isTerminated()) {
            log.info("PDF Processor queue size {}", processorQueueSize);
            log.info("PDF Processor executor service is terminated successfully");
        } else {
            log.error("PDF Processor queue size {}", processorQueueSize);
            log.error("PDF Processor executor service shut down is not completed");
        }

        int zipProcessorQueueSize = zipProcessorWorkQueue == null ? 0 : zipProcessorWorkQueue.size();
        if (zipProcessorExecutorService.isTerminated()) {
            log.info("ZIP Processor queue size {}", zipProcessorQueueSize);
            log.info("ZIP Processor executor service is terminated successfully");
        } else {
            log.error("ZIP Processor queue size {}", zipProcessorQueueSize);
            log.error("ZIP Processor executor service shut down is not completed");
        }
    }
}