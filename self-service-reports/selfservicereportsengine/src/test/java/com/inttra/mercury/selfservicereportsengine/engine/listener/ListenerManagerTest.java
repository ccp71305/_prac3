package com.inttra.mercury.selfservicereportsengine.engine.listener;

import com.inttra.mercury.listener.Listener;
import io.dropwizard.lifecycle.Managed;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ListenerManagerTest {

    @Mock
    private Listener mockListener;

    private ListenerManager listenerManager;
    private final int delayInSeconds = 30;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        listenerManager = new ListenerManager(mockListener, delayInSeconds);
    }

    @Test
    public void testConstructor() {
        // Test constructor with valid parameters
        ListenerManager manager = new ListenerManager(mockListener, 60);
        assertNotNull(manager);
    }

    @Test
    public void testConstructorWithZeroDelay() {
        // Test constructor with zero delay
        ListenerManager manager = new ListenerManager(mockListener, 0);
        assertNotNull(manager);
    }

    @Test
    public void testConstructorWithNegativeDelay() {
        // Test constructor with negative delay
        ListenerManager manager = new ListenerManager(mockListener, -1);
        assertNotNull(manager);
    }

    @Test
    public void testConstructorWithNullListener() {
        // Test constructor with null listener - should not throw exception during construction
        try {
            ListenerManager manager = new ListenerManager(null, delayInSeconds);
            assertNotNull(manager);
        } catch (Exception e) {
            fail("Constructor should not throw exception: " + e.getMessage());
        }
    }

    @Test
    public void testStart() throws Exception {
        // Test that start method calls scheduleWithFixedDelay
        listenerManager.start();
        
        // We can't directly verify the executor call since it's created internally
        // But we can verify the method doesn't throw an exception
        try {
            listenerManager.start();
        } catch (Exception e) {
            fail("Start should not throw exception: " + e.getMessage());
        }
    }

    @Test
    public void testStartMultipleTimes() throws Exception {
        // Test calling start multiple times
        listenerManager.start();
        listenerManager.start();
        listenerManager.start();
        
        // Should not throw any exceptions
        try {
            listenerManager.start();
        } catch (Exception e) {
            fail("Multiple starts should not throw exception: " + e.getMessage());
        }
    }

    @Test
    public void testStop() throws Exception {
        // Test that stop method calls listener.shutdown() and executor.shutdown()
        listenerManager.stop();
        
        verify(mockListener, times(1)).shutdown();
        // We can't verify executor.shutdown() directly since it's created internally
    }

    @Test
    public void testStopMultipleTimes() throws Exception {
        // Test calling stop multiple times
        listenerManager.stop();
        listenerManager.stop();
        listenerManager.stop();
        
        verify(mockListener, times(3)).shutdown();
    }

    @Test
    public void testStopWithoutStart() throws Exception {
        // Test calling stop without start
        try {
            listenerManager.stop();
        } catch (Exception e) {
            fail("Stop without start should not throw exception: " + e.getMessage());
        }
        verify(mockListener, times(1)).shutdown();
    }

    @Test
    public void testStartAndStop() throws Exception {
        // Test normal start and stop sequence
        listenerManager.start();
        listenerManager.stop();
        
        verify(mockListener, times(1)).shutdown();
    }

    @Test
    public void testStopWhenListenerThrowsException() throws Exception {
        // Test stop when listener.shutdown() throws exception
        doThrow(new RuntimeException("Listener shutdown failed")).when(mockListener).shutdown();
        
        try {
            listenerManager.stop();
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Listener shutdown failed", e.getMessage());
        }
        verify(mockListener, times(1)).shutdown();
    }

    @Test
    public void testImplementsManagedInterface() {
        // Test that ListenerManager implements Managed interface
        assertTrue(listenerManager instanceof Managed);
    }

    @Test
    public void testStartWithNullListener() throws Exception {
        // Test start with null listener
        ListenerManager managerWithNullListener = new ListenerManager(null, delayInSeconds);
        
        // Should throw NullPointerException when trying to schedule
        try {
            managerWithNullListener.start();
            fail("Expected NullPointerException to be thrown");
        } catch (NullPointerException e) {
            // Expected exception
        }
    }

    @Test
    public void testStopWithNullListener() throws Exception {
        // Test stop with null listener
        ListenerManager managerWithNullListener = new ListenerManager(null, delayInSeconds);
        
        // Should throw NullPointerException when trying to call shutdown
        try {
            managerWithNullListener.stop();
            fail("Expected NullPointerException to be thrown");
        } catch (NullPointerException e) {
            // Expected exception
        }
    }

    @Test
    public void testDelayConfiguration() {
        // Test different delay configurations
        ListenerManager manager1 = new ListenerManager(mockListener, 10);
        ListenerManager manager2 = new ListenerManager(mockListener, 60);
        ListenerManager manager3 = new ListenerManager(mockListener, 300);
        
        assertNotNull(manager1);
        assertNotNull(manager2);
        assertNotNull(manager3);
    }

    @Test
    public void testExecutorServiceCreation() throws Exception {
        // Test that executor service is properly created and used
        listenerManager.start();
        
        // Verify that the listener doesn't get called immediately in the test
        // (since we're not actually waiting for the scheduled execution)
        verify(mockListener, never()).startup();
    }

    @Test
    public void testResourceCleanup() throws Exception {
        // Test proper resource cleanup
        listenerManager.start();
        listenerManager.stop();
        
        // After stop, executor should be shutdown
        // We can verify listener.shutdown() was called
        verify(mockListener, times(1)).shutdown();
    }

    @Test
    public void testConcurrentStartStop() throws Exception {
        // Test concurrent start and stop operations
        Thread startThread = new Thread(new Runnable() {
            public void run() {
                try {
                    listenerManager.start();
                } catch (Exception e) {
                    fail("Start failed: " + e.getMessage());
                }
            }
        });
        
        Thread stopThread = new Thread(new Runnable() {
            public void run() {
                try {
                    listenerManager.stop();
                } catch (Exception e) {
                    fail("Stop failed: " + e.getMessage());
                }
            }
        });
        
        startThread.start();
        stopThread.start();
        
        startThread.join(1000);
        stopThread.join(1000);
        
        // Both operations should complete without deadlock
        assertFalse(startThread.isAlive());
        assertFalse(stopThread.isAlive());
    }

    @Test
    public void testStartAfterStop() throws Exception {
        // Test starting again after stop - should fail as executor is terminated
        listenerManager.start();
        listenerManager.stop();

        // Starting again should throw RejectedExecutionException
        try {
            listenerManager.start();
            fail("Expected RejectedExecutionException to be thrown");
        } catch (Exception e) {
            assertTrue("Expected RejectedExecutionException or similar",
                    e.getMessage().contains("rejected") ||
                            e instanceof java.util.concurrent.RejectedExecutionException);
        }
    }
}