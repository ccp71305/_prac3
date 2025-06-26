package com.inttra.mercury.webbl.config;

import io.dropwizard.core.setup.Environment;
import io.dropwizard.lifecycle.setup.LifecycleEnvironment;
import org.eclipse.jetty.util.component.LifeCycle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Queue;
import java.util.concurrent.ExecutorService;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


class WebBLLifecycleListenerTest {

    private Environment environment;
    private ExecutorService outboundExecutorService;
    private ExecutorService pdfProcessorExecutorService;
    private ExecutorService zipProcessorExecutorService;
    private Queue outboundWorkQueue;
    private Queue pdfProcessorWorkQueue;
    private Queue zipProcessorWorkQueue;
    private WebBLLifecycleListener listener;

    @BeforeEach
    void setUp() {
        environment = mock(Environment.class);
        outboundExecutorService = mock(ExecutorService.class);
        pdfProcessorExecutorService = mock(ExecutorService.class);
        zipProcessorExecutorService = mock(ExecutorService.class);
        outboundWorkQueue = mock(Queue.class);
        pdfProcessorWorkQueue = mock(Queue.class);
        zipProcessorWorkQueue = mock(Queue.class);

        listener = new WebBLLifecycleListener(
                environment,
                outboundExecutorService,
                outboundWorkQueue,
                zipProcessorExecutorService,
                zipProcessorWorkQueue,
                pdfProcessorExecutorService,
                pdfProcessorWorkQueue
        );
    }

    @Test
    void testLifeCycleStarting() {
        LifeCycle event = mock(LifeCycle.class);
        listener.lifeCycleStarting(event);
        // Verify log output manually if needed
    }

    @Test
    void testLifeCycleStarted() {
        LifeCycle event = mock(LifeCycle.class);
        LifecycleEnvironment lifecycleEnvironment = mock(LifecycleEnvironment.class);
        when(environment.lifecycle()).thenReturn(lifecycleEnvironment);
        when(lifecycleEnvironment.getManagedObjects()).thenReturn(Collections.emptyList());

        listener.lifeCycleStarted(event);
        verify(environment.lifecycle(), times(1)).getManagedObjects();
    }

    @Test
    void testLifeCycleFailure() {
        LifeCycle event = mock(LifeCycle.class);
        Throwable cause = new RuntimeException("Test exception");
        listener.lifeCycleFailure(event, cause);
        // Verify log output manually if needed
    }

    @Test
    void testLifeCycleStopping() {
        LifeCycle event = mock(LifeCycle.class);
        listener.lifeCycleStopping(event);
        // Verify log output manually if needed
    }

    @Test
    void testLifeCycleStopped() {
        LifeCycle event = mock(LifeCycle.class);
        LifecycleEnvironment lifecycleEnvironment = mock(LifecycleEnvironment.class);
        when(environment.lifecycle()).thenReturn(lifecycleEnvironment);
        when(lifecycleEnvironment.getManagedObjects()).thenReturn(Collections.emptyList());
        when(outboundExecutorService.isTerminated()).thenReturn(true);
        when(pdfProcessorExecutorService.isTerminated()).thenReturn(true);
        when(zipProcessorExecutorService.isTerminated()).thenReturn(true);
        when(outboundWorkQueue.size()).thenReturn(0);
        when(pdfProcessorWorkQueue.size()).thenReturn(0);
        when(zipProcessorWorkQueue.size()).thenReturn(0);

        listener.lifeCycleStopped(event);

        verify(environment.lifecycle(), times(1)).getManagedObjects();
        verify(outboundExecutorService, times(1)).isTerminated();
        verify(pdfProcessorExecutorService, times(1)).isTerminated();
        verify(zipProcessorExecutorService, times(1)).isTerminated();
        verify(outboundWorkQueue, times(1)).size();
        verify(pdfProcessorWorkQueue, times(1)).size();
        verify(zipProcessorWorkQueue, times(1)).size();
    }
}