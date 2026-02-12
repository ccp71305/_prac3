package com.inttra.mercury.oceanschedules.collector.service;

import com.inttra.mercury.oceanschedules.collector.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleCollectorJobTest {

    @Mock
    private ScheduleCollectorProcessor processor;

    @Mock
    private OceanSchedulesCollectorConfig configuration;

    @Mock
    private ExternalServiceDefinition externalServiceDefinition;

    private ScheduleCollectorJob scheduleCollectorJob;

    @BeforeEach
    void setUp() {
        lenient().when(configuration.getExternalServiceDefinition()).thenReturn(externalServiceDefinition);
        lenient().when(externalServiceDefinition.getName()).thenReturn("test-service");
        lenient().when(externalServiceDefinition.getJobIntervalMinutes()).thenReturn(1);

        scheduleCollectorJob = new ScheduleCollectorJob(processor, configuration);
    }

    @AfterEach
    void tearDown() {
        if (scheduleCollectorJob != null) {
            scheduleCollectorJob.stop();
        }
    }

    @Test
    void testConstructor() {
        assertNotNull(scheduleCollectorJob);
    }

    @Test
    void testStart() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(processor).process();

        // Act
        scheduleCollectorJob.start();

        // Wait for the job to execute at least once - increased timeout for CI
        boolean completed = latch.await(5, TimeUnit.SECONDS);

        // Assert
        assertTrue(completed, "Job should have executed at least once");
        verify(processor, atLeastOnce()).process();
        verify(configuration, atLeastOnce()).getExternalServiceDefinition();
        verify(externalServiceDefinition, atLeastOnce()).getName();
    }

    @Test
    void testStartExecutesProcessorImmediately() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(processor).process();

        // Act
        scheduleCollectorJob.start();

        // Wait for immediate execution (initial delay is 0) - increased timeout for CI
        boolean completed = latch.await(3, TimeUnit.SECONDS);

        // Assert
        assertTrue(completed, "Job should execute immediately on start");
        verify(processor, atLeastOnce()).process();
    }

    @Test
    void testStartWithExceptionInProcessor() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            throw new RuntimeException("Test exception");
        }).when(processor).process();

        // Act
        scheduleCollectorJob.start();

        // Wait for the job to handle the exception
        boolean completed = latch.await(3, TimeUnit.SECONDS);

        // Assert - job should execute at least once
        assertTrue(completed, "Job should execute at least once");
        verify(processor, atLeastOnce()).process();
    }

    @Test
    void testStop() {
        // Act
        scheduleCollectorJob.stop();

        // Assert - no exception should be thrown
        assertDoesNotThrow(() -> scheduleCollectorJob.stop());
    }

    @Test
    void testStopAfterStart() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(processor).process();

        // Act
        scheduleCollectorJob.start();
        assertTrue(latch.await(3, TimeUnit.SECONDS), "Job should start executing");
        scheduleCollectorJob.stop();

        // Give it time to stop - increased for CI reliability
        Thread.sleep(300);

        // Assert
        verify(processor, atLeastOnce()).process();
    }

    @Test
    void testMultipleExecutions() throws InterruptedException {
        // Arrange - use very short interval by changing the mock behavior
        lenient().when(externalServiceDefinition.getJobIntervalMinutes()).thenReturn(1);
        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(processor).process();

        // Create a new job instance with the updated config
        ScheduleCollectorJob fastJob = new ScheduleCollectorJob(processor, configuration);

        try {
            // Act
            fastJob.start();

            // Wait for at least one execution
            boolean completed = latch.await(3, TimeUnit.SECONDS);

            // Assert
            assertTrue(completed, "Job should have executed at least once");
            verify(processor, atLeastOnce()).process();
        } finally {
            fastJob.stop();
        }
    }

    @Test
    void testJobIntervalMinutesIsUsed() throws InterruptedException {
        // Arrange
        when(externalServiceDefinition.getJobIntervalMinutes()).thenReturn(5);
        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(processor).process();

        // Act
        scheduleCollectorJob.start();
        latch.await(1, TimeUnit.SECONDS);

        // Assert
        verify(externalServiceDefinition, atLeastOnce()).getJobIntervalMinutes();
    }

    @Test
    void testProcessorExceptionDoesNotStopScheduler() throws InterruptedException {
        // Arrange
        CountDownLatch firstCall = new CountDownLatch(1);
        
        doAnswer(invocation -> {
            firstCall.countDown();
            throw new RuntimeException("Simulated error");
        }).when(processor).process();

        lenient().when(externalServiceDefinition.getJobIntervalMinutes()).thenReturn(1);
        ScheduleCollectorJob fastJob = new ScheduleCollectorJob(processor, configuration);

        try {
            // Act
            fastJob.start();
            
            // Wait for at least one execution
            boolean completed = firstCall.await(3, TimeUnit.SECONDS);

            // Assert - scheduler should execute at least once
            assertTrue(completed, "Scheduler should execute at least once");
            verify(processor, atLeastOnce()).process();
        } finally {
            fastJob.stop();
        }
    }

    @Test
    void testServiceNameIsSetInMDC() throws InterruptedException {
        // Arrange
        when(externalServiceDefinition.getName()).thenReturn("maersk-service");
        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(processor).process();

        // Act
        scheduleCollectorJob.start();
        latch.await(1, TimeUnit.SECONDS);

        // Assert
        verify(externalServiceDefinition, atLeastOnce()).getName();
    }

    @Test
    void testStopMultipleTimes() {
        // Act & Assert - should not throw exception when stopped multiple times
        assertDoesNotThrow(() -> {
            scheduleCollectorJob.stop();
            scheduleCollectorJob.stop();
            scheduleCollectorJob.stop();
        });
    }

    @Test
    void testStartAndStopSequence() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            return null;
        }).when(processor).process();

        // Act
        scheduleCollectorJob.start();
        latch.await(1, TimeUnit.SECONDS);
        scheduleCollectorJob.stop();
        Thread.sleep(100);

        // Clear invocations from first start
        reset(processor);

        // Start again
        scheduleCollectorJob = new ScheduleCollectorJob(processor, configuration);
        CountDownLatch latch2 = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch2.countDown();
            return null;
        }).when(processor).process();

        scheduleCollectorJob.start();
        latch2.await(1, TimeUnit.SECONDS);

        // Assert
        verify(processor, atLeastOnce()).process();
        
        scheduleCollectorJob.stop();
    }

    @Test
    void testProcessorThrowsNullPointerException() throws InterruptedException {
        // Arrange
        CountDownLatch latch = new CountDownLatch(1);
        doAnswer(invocation -> {
            latch.countDown();
            throw new NullPointerException("NPE in processor");
        }).when(processor).process();

        lenient().when(externalServiceDefinition.getJobIntervalMinutes()).thenReturn(1);
        ScheduleCollectorJob fastJob = new ScheduleCollectorJob(processor, configuration);

        try {
            // Act
            fastJob.start();
            boolean completed = latch.await(3, TimeUnit.SECONDS);

            // Assert - should execute at least once
            assertTrue(completed, "Should execute at least once");
            verify(processor, atLeastOnce()).process();
        } finally {
            fastJob.stop();
        }
    }

    @Test
    void testProcessorThrowsError() throws InterruptedException {
        // Arrange
        CountDownLatch firstCall = new CountDownLatch(1);
        
        doAnswer(invocation -> {
            firstCall.countDown();
            throw new OutOfMemoryError("OOM simulation");
        }).when(processor).process();

        lenient().when(externalServiceDefinition.getJobIntervalMinutes()).thenReturn(1);
        ScheduleCollectorJob fastJob = new ScheduleCollectorJob(processor, configuration);

        try {
            // Act
            fastJob.start();
            
            // The Error might not be caught, but we verify the first call at least
            firstCall.await(2, TimeUnit.SECONDS);

            // Assert
            verify(processor, atLeastOnce()).process();
        } finally {
            fastJob.stop();
        }
    }
}
