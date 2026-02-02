package com.inttra.mercury.oceanschedules.portpair.generator;

import com.inttra.mercury.oceanschedules.process.common.listener.SqsThreadPoolListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ListenerExecutor}.
 * Tests SQS listener execution and lifecycle management.
 */
class ListenerExecutorTest {

    @Mock
    private SqsThreadPoolListener mockListener1;

    @Mock
    private SqsThreadPoolListener mockListener2;

    @Mock
    private SqsThreadPoolListener mockListener3;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testConstructor_SingleListener() {
        // Given: single listener
        List<SqsThreadPoolListener> listeners = Collections.singletonList(mockListener1);

        // When: creating executor
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // Then: should be created successfully
        assertNotNull(executor, "ListenerExecutor should be instantiated");
    }

    @Test
    void testConstructor_MultipleListeners() {
        // Given: multiple listeners
        List<SqsThreadPoolListener> listeners = Arrays.asList(mockListener1, mockListener2, mockListener3);

        // When: creating executor
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // Then: should be created successfully
        assertNotNull(executor, "ListenerExecutor should be instantiated with multiple listeners");
    }

    @Test
    void testStartListening_SingleListener() throws Exception {
        // Given: single listener that completes quickly
        List<SqsThreadPoolListener> listeners = Collections.singletonList(mockListener1);
        doNothing().when(mockListener1).start();
        
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // When: starting listening
        executor.startListening();

        // Give time for thread to execute
        Thread.sleep(100);

        // Then: listener should be started
        verify(mockListener1, times(1)).start();
    }

    @Test
    void testStartListening_MultipleListeners() throws Exception {
        // Given: multiple listeners
        List<SqsThreadPoolListener> listeners = Arrays.asList(mockListener1, mockListener2);
        doNothing().when(mockListener1).start();
        doNothing().when(mockListener2).start();
        
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // When: starting listening
        executor.startListening();

        // Give time for threads to execute
        Thread.sleep(100);

        // Then: all listeners should be started
        verify(mockListener1, times(1)).start();
        verify(mockListener2, times(1)).start();
    }

    @Test
    void testStartListening_WithNullListener() throws Exception {
        // Given: list with null listener
        List<SqsThreadPoolListener> listeners = Arrays.asList(mockListener1, null, mockListener2);
        doNothing().when(mockListener1).start();
        doNothing().when(mockListener2).start();
        
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // When: starting listening
        executor.startListening();

        // Give time for threads to execute
        Thread.sleep(100);

        // Then: non-null listeners should be started
        verify(mockListener1, times(1)).start();
        verify(mockListener2, times(1)).start();
    }

    @Test
    void testStartListening_ListenerThrowsException() throws Exception {
        // Given: listener that throws exception
        List<SqsThreadPoolListener> listeners = Collections.singletonList(mockListener1);
        doThrow(new RuntimeException("Listener error")).when(mockListener1).start();
        
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // When: starting listening
        executor.startListening();

        // Give time for thread to execute
        Thread.sleep(100);

        // Then: exception should be caught and logged
        verify(mockListener1, times(1)).start();
    }

    @Test
    void testWaitForCompletion_QuickCompletion() throws Exception {
        // Given: listener that completes quickly
        List<SqsThreadPoolListener> listeners = Collections.singletonList(mockListener1);
        doNothing().when(mockListener1).start();
        doNothing().when(mockListener1).stop();
        
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // When: starting and waiting
        executor.startListening();
        
        // Use a separate thread to avoid blocking test
        Thread waitThread = new Thread(() -> executor.waitForCompletion());
        waitThread.start();
        
        // Give time for completion
        waitThread.join(1000);

        // Then: should complete and stop listener
        verify(mockListener1, times(1)).stop();
    }

    @Test
    void testWaitForCompletion_MultipleListeners() throws Exception {
        // Given: multiple listeners
        List<SqsThreadPoolListener> listeners = Arrays.asList(mockListener1, mockListener2);
        doNothing().when(mockListener1).start();
        doNothing().when(mockListener2).start();
        doNothing().when(mockListener1).stop();
        doNothing().when(mockListener2).stop();
        
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // When: starting and waiting
        executor.startListening();
        
        Thread waitThread = new Thread(() -> executor.waitForCompletion());
        waitThread.start();
        waitThread.join(1000);

        // Then: should stop all listeners
        verify(mockListener1, times(1)).stop();
        verify(mockListener2, times(1)).stop();
    }

    @Test
    void testWaitForCompletion_StopThrowsException() throws Exception {
        // Given: listener stop throws exception
        List<SqsThreadPoolListener> listeners = Collections.singletonList(mockListener1);
        doNothing().when(mockListener1).start();
        doThrow(new RuntimeException("Stop error")).when(mockListener1).stop();
        
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // When: starting and waiting
        executor.startListening();
        
        Thread waitThread = new Thread(() -> executor.waitForCompletion());
        waitThread.start();
        waitThread.join(1000);

        // Then: should attempt to stop despite exception
        verify(mockListener1, times(1)).stop();
    }

    @Test
    void testWaitForCompletion_InterruptedException() throws Exception {
        // Given: listener that takes long time
        List<SqsThreadPoolListener> listeners = Collections.singletonList(mockListener1);
        doAnswer(invocation -> {
            Thread.sleep(10000); // Long sleep
            return null;
        }).when(mockListener1).start();
        doNothing().when(mockListener1).stop();
        
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // When: starting listening and interrupting wait
        executor.startListening();
        
        Thread waitThread = new Thread(() -> {
            try {
                executor.waitForCompletion();
            } catch (Exception e) {
                // Expected
            }
        });
        waitThread.start();
        
        // Interrupt the wait
        Thread.sleep(100);
        waitThread.interrupt();
        waitThread.join(1000);

        // Then: should still call stop
        verify(mockListener1, times(1)).stop();
    }

    @Test
    void testExecutorThreadPool_ParallelExecution() throws Exception {
        // Given: multiple listeners that execute in parallel
        List<SqsThreadPoolListener> listeners = Arrays.asList(mockListener1, mockListener2, mockListener3);
        
        CountDownLatch startLatch = new CountDownLatch(3);
        
        doAnswer(invocation -> {
            startLatch.countDown();
            Thread.sleep(50); // Simulate work
            return null;
        }).when(mockListener1).start();
        
        doAnswer(invocation -> {
            startLatch.countDown();
            Thread.sleep(50);
            return null;
        }).when(mockListener2).start();
        
        doAnswer(invocation -> {
            startLatch.countDown();
            Thread.sleep(50);
            return null;
        }).when(mockListener3).start();
        
        doNothing().when(mockListener1).stop();
        doNothing().when(mockListener2).stop();
        doNothing().when(mockListener3).stop();
        
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // When: starting listening
        long startTime = System.currentTimeMillis();
        executor.startListening();
        
        // Wait for all to start
        assertTrue(startLatch.await(500, TimeUnit.MILLISECONDS), 
                "All listeners should start in parallel");
        
        long elapsedTime = System.currentTimeMillis() - startTime;
        
        // Then: should execute in parallel (not sequentially)
        // If sequential, would take 150ms+, parallel should be ~50ms
        assertTrue(elapsedTime < 120, 
                "Listeners should execute in parallel, not sequentially");
    }

    @Test
    void testExecutorThreadPool_CorrectNumberOfThreads() throws Exception {
        // Given: 3 listeners
        List<SqsThreadPoolListener> listeners = Arrays.asList(mockListener1, mockListener2, mockListener3);
        doNothing().when(mockListener1).start();
        doNothing().when(mockListener2).start();
        doNothing().when(mockListener3).start();
        
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // When: starting listening
        executor.startListening();

        // Give time for all threads to start
        Thread.sleep(100);

        // Then: all 3 listeners should be started (implying 3 threads were created)
        verify(mockListener1, times(1)).start();
        verify(mockListener2, times(1)).start();
        verify(mockListener3, times(1)).start();
    }

    @Test
    void testShutdown_GracefulShutdown() throws Exception {
        // Given: listener that completes quickly
        List<SqsThreadPoolListener> listeners = Collections.singletonList(mockListener1);
        doNothing().when(mockListener1).start();
        doNothing().when(mockListener1).stop();
        
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // When: starting, waiting, and allowing shutdown
        executor.startListening();
        
        Thread waitThread = new Thread(() -> executor.waitForCompletion());
        waitThread.start();
        waitThread.join(2000);

        // Then: should shutdown gracefully
        assertFalse(waitThread.isAlive(), "Wait thread should complete");
        verify(mockListener1, times(1)).stop();
    }

    @Test
    void testCountDownLatch_CorrectCount() throws Exception {
        // Given: 2 listeners
        List<SqsThreadPoolListener> listeners = Arrays.asList(mockListener1, mockListener2);
        
        // Mock listeners to complete immediately
        doNothing().when(mockListener1).start();
        doNothing().when(mockListener2).start();
        doNothing().when(mockListener1).stop();
        doNothing().when(mockListener2).stop();
        
        ListenerExecutor executor = new ListenerExecutor(listeners);

        // When: starting and waiting
        executor.startListening();
        
        Thread waitThread = new Thread(() -> executor.waitForCompletion());
        waitThread.start();
        
        // Give enough time for completion
        waitThread.join(1000);

        // Then: wait should complete (latch counted down twice)
        assertFalse(waitThread.isAlive(), "Wait should complete after both listeners finish");
    }

}
