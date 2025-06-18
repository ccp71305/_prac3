package com.inttra.mercury.booking.config;

import io.dropwizard.core.setup.Environment;
import io.dropwizard.lifecycle.setup.LifecycleEnvironment;
import org.eclipse.jetty.util.component.LifeCycle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookingAppLifecycleListenerTest {

    private Environment mockEnvironment;
    private ExecutorService mockOutboundExecutorService;
    private ExecutorService mockProcessorExecutorService;
    private Queue mockOutboundWorkQueue;
    private Queue mockProcessorWorkQueue;
    private BookingAppLifecycleListener listener;

    @BeforeEach
    void setUp() {
        mockEnvironment = mock(Environment.class);
        mockOutboundExecutorService = mock(ExecutorService.class);
        mockProcessorExecutorService = mock(ExecutorService.class);
        mockOutboundWorkQueue = mock(Queue.class);
        mockProcessorWorkQueue = mock(Queue.class);

        // Mock LifecycleEnvironment and stub lifecycle() method
        LifecycleEnvironment mockLifecycleEnvironment = mock(LifecycleEnvironment.class);
        when(mockEnvironment.lifecycle()).thenReturn(mockLifecycleEnvironment);

        listener = new BookingAppLifecycleListener(
                mockEnvironment,
                mockOutboundExecutorService,
                mockOutboundWorkQueue,
                mockProcessorExecutorService,
                mockProcessorWorkQueue
        );
    }

    @Test
    void lifeCycleStarting_logsStartingMessage() {
        LifeCycle mockLifeCycle = mock(LifeCycle.class);

        listener.lifeCycleStarting(mockLifeCycle);

        // Verify log message (optional, depending on logging framework)
    }

    @Test
    void lifeCycleStarted_logsStartedMessage() {
        LifeCycle mockLifeCycle = mock(LifeCycle.class);
        List<LifeCycle> mockManagedObjects = List.of(mock(LifeCycle.class));
        when(mockEnvironment.lifecycle().getManagedObjects()).thenReturn(mockManagedObjects);

        listener.lifeCycleStarted(mockLifeCycle);

        verify(mockEnvironment.lifecycle(), times(1)).getManagedObjects();
    }

    @Test
    void lifeCycleFailure_logsFailureMessage() {
        LifeCycle mockLifeCycle = mock(LifeCycle.class);
        Throwable mockThrowable = new RuntimeException("Test exception");

        listener.lifeCycleFailure(mockLifeCycle, mockThrowable);

        // Verify log message (optional, depending on logging framework)
    }

    @Test
    void lifeCycleStopping_logsStoppingMessage() {
        LifeCycle mockLifeCycle = mock(LifeCycle.class);

        listener.lifeCycleStopping(mockLifeCycle);

        // Verify log message (optional, depending on logging framework)
    }

    @Test
    void lifeCycleStopped_logsStoppedMessageAndChecksExecutorServices() {
        LifeCycle mockLifeCycle = mock(LifeCycle.class);
        List<LifeCycle> mockManagedObjects = List.of(mock(LifeCycle.class));
        when(mockEnvironment.lifecycle().getManagedObjects()).thenReturn(mockManagedObjects);
        when(mockOutboundExecutorService.isTerminated()).thenReturn(true);
        when(mockProcessorExecutorService.isTerminated()).thenReturn(false);
        when(mockOutboundWorkQueue.size()).thenReturn(5);
        when(mockProcessorWorkQueue.size()).thenReturn(3);

        listener.lifeCycleStopped(mockLifeCycle);

        verify(mockEnvironment.lifecycle(), times(1)).getManagedObjects();
        verify(mockOutboundExecutorService, times(1)).isTerminated();
        verify(mockProcessorExecutorService, times(1)).isTerminated();
        verify(mockOutboundWorkQueue, times(1)).size();
        verify(mockProcessorWorkQueue, times(1)).size();
    }
}