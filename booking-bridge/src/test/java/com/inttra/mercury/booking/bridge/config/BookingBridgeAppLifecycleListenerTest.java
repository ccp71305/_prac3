package com.inttra.mercury.booking.bridge.config;

import com.inttra.mercury.booking.bridge.mq.MQService;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.lifecycle.setup.LifecycleEnvironment;
import org.eclipse.jetty.util.component.LifeCycle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ExecutorService;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookingBridgeAppLifecycleListenerTest {

    @Mock
    private Environment environment;

    @Mock
    private ExecutorService processorExecutorService;

    @Mock
    private Queue<Object> processorWorkQueue;

    @Mock
    private MQService mqService;


    private BookingBridgeAppLifecycleListener listener;

    @BeforeEach
    void setUp() {
        listener = new BookingBridgeAppLifecycleListener(environment, processorExecutorService, processorWorkQueue, mqService);
    }

    @Test
    void testLifeCycleStarted() {
        org.eclipse.jetty.util.component.LifeCycle event = mock(org.eclipse.jetty.util.component.LifeCycle.class);
        LifecycleEnvironment lifecycleEnvironment = mock(LifecycleEnvironment.class);
        when(environment.lifecycle()).thenReturn(lifecycleEnvironment);
        when(lifecycleEnvironment.getManagedObjects()).thenReturn(Collections.emptyList());

        listener.lifeCycleStarted(event);
        verify(environment.lifecycle(), times(1)).getManagedObjects();
    }

   /* @Test
    void lifeCycleStarted_logsStartedMessageAndManagedObjects() {
        org.eclipse.jetty.util.component.LifeCycle event = mock(org.eclipse.jetty.util.component.LifeCycle.class);
        LifeCycle managedObject = mock(LifeCycle.class);
        LifecycleEnvironment lifecycleEnvironment = mock(LifecycleEnvironment.class);
        when(environment.lifecycle()).thenReturn(lifecycleEnvironment);
        when(lifecycleEnvironment.getManagedObjects()).thenReturn((List<org.eclipse.jetty.util.component.LifeCycle>) Collections.singletonList(managedObject));

        listener.lifeCycleStarted(event);

        verify(environment.lifecycle()).getManagedObjects();
        verify(managedObject).isStarted();
    }*/

    @Test
    void testLifeCycleFailure() {
        org.eclipse.jetty.util.component.LifeCycle event = mock(org.eclipse.jetty.util.component.LifeCycle.class);
        Throwable cause = new RuntimeException("Test exception");
        listener.lifeCycleFailure(event, cause);
        // Verify log output manually if needed
    }
    @Test
    void testLifeCycleStopping() {
        org.eclipse.jetty.util.component.LifeCycle event = mock(org.eclipse.jetty.util.component.LifeCycle.class);
        listener.lifeCycleStopping(event);
        // Verify log output manually if needed
    }

    @Test
    void testLifeCycleStopped() {
        org.eclipse.jetty.util.component.LifeCycle event = mock(org.eclipse.jetty.util.component.LifeCycle.class);
        LifecycleEnvironment lifecycleEnvironment = mock(LifecycleEnvironment.class);
        when(environment.lifecycle()).thenReturn(lifecycleEnvironment);
        when(lifecycleEnvironment.getManagedObjects()).thenReturn(Collections.emptyList());
        when(processorExecutorService.isTerminated()).thenReturn(true);

        listener.lifeCycleStopped(event);

        verify(environment.lifecycle(), times(1)).getManagedObjects();
        verify(processorExecutorService, times(1)).isTerminated();
    }

    @Test
    void lifeCycleStopped_withTerminatedExecutorAndMQService_logsSuccessAndClosesMQ() throws Exception {
        org.eclipse.jetty.util.component.LifeCycle event = mock(org.eclipse.jetty.util.component.LifeCycle.class);
        org.eclipse.jetty.util.component.LifeCycle managedObject = mock(LifeCycle.class);
        when(managedObject.isStopped()).thenReturn(true);
        LifecycleEnvironment lifecycleEnvironment = mock(LifecycleEnvironment.class);
        when(environment.lifecycle()).thenReturn(lifecycleEnvironment);
        when(lifecycleEnvironment.getManagedObjects()).thenReturn(List.of(managedObject));
        when(processorExecutorService.isTerminated()).thenReturn(true);
        when(processorWorkQueue.size()).thenReturn(5);

        listener.lifeCycleStopped(event);

        verify(environment.lifecycle()).getManagedObjects();
        verify(managedObject).isStopped();
        verify(processorExecutorService).isTerminated();
        verify(processorWorkQueue).size();
        verify(mqService).close();
    }

    @Test
    void lifeCycleStopped_withNonTerminatedExecutor_logsError() throws Exception {
        org.eclipse.jetty.util.component.LifeCycle event = mock(org.eclipse.jetty.util.component.LifeCycle.class);
        LifeCycle managedObject = mock(LifeCycle.class);
        when(managedObject.isStopped()).thenReturn(false);
        LifecycleEnvironment lifecycleEnvironment = mock(LifecycleEnvironment.class);
        when(environment.lifecycle()).thenReturn(lifecycleEnvironment);
        when(lifecycleEnvironment.getManagedObjects()).thenReturn(List.of(managedObject));
        when(processorExecutorService.isTerminated()).thenReturn(false);
        when(processorWorkQueue.size()).thenReturn(3);

        listener.lifeCycleStopped(event);

        verify(processorExecutorService).isTerminated();
        verify(processorWorkQueue).size();
        verify(mqService).close();
    }

    @Test
    void lifeCycleStopped_withNullProcessorQueue_handlesNullGracefully() throws Exception {
        org.eclipse.jetty.util.component.LifeCycle event = mock(org.eclipse.jetty.util.component.LifeCycle.class);
        listener = new BookingBridgeAppLifecycleListener(environment, processorExecutorService, null, mqService);
        org.eclipse.jetty.util.component.LifeCycle managedObject = mock(LifeCycle.class);
        LifecycleEnvironment lifecycleEnvironment = mock(LifecycleEnvironment.class);
        when(environment.lifecycle()).thenReturn(lifecycleEnvironment);
        when(lifecycleEnvironment.getManagedObjects()).thenReturn(List.of(managedObject));
        when(processorExecutorService.isTerminated()).thenReturn(true);

        listener.lifeCycleStopped(event);

        verify(processorExecutorService).isTerminated();
        verify(mqService).close();
    }

   /* @Test
    void lifeCycleStopped_withNullMQService_handlesNullGracefully() {
        listener = new BookingBridgeAppLifecycleListener(environment, processorExecutorService, processorWorkQueue, null);
        LifeCycle managedObject = mock(LifeCycle.class);
        when(environment.lifecycle()).thenReturn(lifecycleManager);
        when(lifecycleManager.getManagedObjects()).thenReturn(List.of(managedObject));
        when(processorExecutorService.isTerminated()).thenReturn(true);
        when(processorWorkQueue.size()).thenReturn(0);

        listener.lifeCycleStopped(lifeCycle);

        verify(processorExecutorService).isTerminated();
        verify(processorWorkQueue).size();
    }

    @Test
    void lifeCycleStopped_whenMQServiceCloseThrowsException_wrapsInRuntimeException() throws Exception {
        LifeCycle managedObject = mock(LifeCycle.class);
        when(environment.lifecycle()).thenReturn(lifecycleManager);
        when(lifecycleManager.getManagedObjects()).thenReturn(List.of(managedObject));
        when(processorExecutorService.isTerminated()).thenReturn(true);
        when(processorWorkQueue.size()).thenReturn(2);
        Exception closeException = new Exception("MQ close failed");
        doThrow(closeException).when(mqService).close();

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                listener.lifeCycleStopped(lifeCycle)
        );

        assertEquals(closeException, exception.getCause());
        verify(mqService).close();
    }*/
}
