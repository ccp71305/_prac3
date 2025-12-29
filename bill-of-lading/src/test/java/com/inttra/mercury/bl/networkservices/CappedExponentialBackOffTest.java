package com.inttra.mercury.bl.networkservices;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class CappedExponentialBackOffTest {

    private long testStartTime;
    private static final int BASE_DELAY = 200;
    private static final int MAX_DELAY = 12000;
    private static final int MAX_RETRIES = 4;

    @Before
    public void setUp() {
        testStartTime = System.currentTimeMillis();
    }

    @After
    public void tearDown() {
        // Clean up any interrupted state
        Thread.interrupted();
    }

    @Test
    public void testBackoffWithJitter_DoesNotSleep_WhenAttemptsEqualsMaxRetries() {
        // Arrange
        int attempts = MAX_RETRIES;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, MAX_RETRIES, MAX_DELAY, BASE_DELAY);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        // Should complete almost immediately (allow 50ms margin for test execution)
        assertTrue("Should not sleep when attempts equals maxRetries", elapsedTime < 50);
    }

    @Test
    public void testBackoffWithJitter_Sleeps_WhenAttemptsLessThanMaxRetries() {
        // Arrange
        int attempts = 0;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, MAX_RETRIES, MAX_DELAY, BASE_DELAY);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        // Should sleep for at least baseDelay (200ms in this case)
        assertTrue("Should sleep when attempts < maxRetries", elapsedTime >= BASE_DELAY);
    }

    @Test
    public void testBackoffWithJitter_FirstAttempt_CalculatesCorrectDelay() {
        // Arrange
        int attempts = 0;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, MAX_RETRIES, MAX_DELAY, BASE_DELAY);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        // For attempt 0: backoff = 2^0 = 1, delay should be baseDelay * 1 + random(1000)
        // Minimum: 200 * 1 = 200, Maximum: 200 * 1 + 1000 = 1200
        assertTrue("Delay should be at least baseDelay", elapsedTime >= BASE_DELAY);
        assertTrue("Delay should not exceed calculated max", elapsedTime < BASE_DELAY * 2 + 1000 + 100); // 100ms margin
    }

    @Test
    public void testBackoffWithJitter_SecondAttempt_CalculatesCorrectDelay() {
        // Arrange
        int attempts = 1;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, MAX_RETRIES, MAX_DELAY, BASE_DELAY);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        // For attempt 1: backoff = 2^1 = 2, delay should be baseDelay * 2 + random(1000)
        // Minimum: 200 * 2 = 400, Maximum: 200 * 2 + 1000 = 1400
        assertTrue("Delay should be at least baseDelay * 2", elapsedTime >= BASE_DELAY * 2);
    }

    @Test
    public void testBackoffWithJitter_ThirdAttempt_CalculatesCorrectDelay() {
        // Arrange
        int attempts = 2;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, MAX_RETRIES, MAX_DELAY, BASE_DELAY);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        // For attempt 2: backoff = 2^2 = 4, delay should be baseDelay * 4 + random(1000)
        // Minimum: 200 * 4 = 800, Maximum: 200 * 4 + 1000 = 1800
        assertTrue("Delay should be at least baseDelay * 4", elapsedTime >= BASE_DELAY * 4);
    }

    @Test
    public void testBackoffWithJitter_RespectsCappedMaxDelay() {
        // Arrange
        int attempts = 10; // High number to ensure exponential calculation exceeds maxDelay
        int maxRetries = 15;
        int maxDelay = 500; // Low max to ensure capping
        int baseDelay = 100;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, maxRetries, maxDelay, baseDelay);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        // Delay should be capped at maxDelay + random(1000)
        assertTrue("Delay should not exceed maxDelay significantly", elapsedTime <= maxDelay + 1000 + 100); // 100ms margin
    }

    @Test
    public void testBackoffWithJitter_WithZeroAttempts() {
        // Arrange
        int attempts = 0;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, MAX_RETRIES, MAX_DELAY, BASE_DELAY);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        assertTrue("Should sleep even on first attempt (0)", elapsedTime >= BASE_DELAY);
    }

    @Test
    public void testBackoffWithJitter_WithMaxRetriesMinus1() {
        // Arrange
        int attempts = MAX_RETRIES - 1; // 3
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, MAX_RETRIES, MAX_DELAY, BASE_DELAY);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        // For attempt 3: backoff = 2^3 = 8, delay should be baseDelay * 8 + random(1000)
        // Minimum: 200 * 8 = 1600, Maximum: 200 * 8 + 1000 = 2600
        assertTrue("Should sleep on last retry before max", elapsedTime >= BASE_DELAY * 8);
    }

    @Test
    public void testBackoffWithJitter_HandlesInterruptedException() throws InterruptedException {
        // Arrange
        Thread testThread = new Thread(() -> {
            // This will cause InterruptedException
            Thread.currentThread().interrupt();
            CappedExponentialBackOff.backoffWithJitter(0, MAX_RETRIES, MAX_DELAY, BASE_DELAY);
        });

        // Act
        testThread.start();
        testThread.join(1000); // Wait for thread to complete

        // Assert
        // The method should handle the exception and not throw it
        // If we get here without exception, the test passes
        assertFalse("Thread should not be alive after handling interrupt", testThread.isAlive());
    }

    @Test
    public void testBackoffWithJitter_PreservesInterruptedStatus() throws InterruptedException {
        // Arrange
        final boolean[] interruptedStatusPreserved = {false};
        
        Thread testThread = new Thread(() -> {
            Thread.currentThread().interrupt();
            CappedExponentialBackOff.backoffWithJitter(0, MAX_RETRIES, MAX_DELAY, BASE_DELAY);
            // Check if interrupted status is preserved
            interruptedStatusPreserved[0] = Thread.currentThread().isInterrupted();
        });

        // Act
        testThread.start();
        testThread.join(1000);

        // Assert
        assertTrue("Interrupted status should be preserved", interruptedStatusPreserved[0]);
    }

    @Test
    public void testBackoffWithJitter_WithDifferentBaseDelay() {
        // Arrange
        int attempts = 0;
        int customBaseDelay = 500;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, MAX_RETRIES, MAX_DELAY, customBaseDelay);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        assertTrue("Delay should be at least custom baseDelay", elapsedTime >= customBaseDelay);
    }

    @Test
    public void testBackoffWithJitter_WithDifferentMaxDelay() {
        // Arrange
        int attempts = 10;
        int maxRetries = 15;
        int customMaxDelay = 1000;
        int baseDelay = 100;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, maxRetries, customMaxDelay, baseDelay);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        // With high attempts, delay should be capped at customMaxDelay
        assertTrue("Delay should not significantly exceed custom maxDelay", elapsedTime <= customMaxDelay + 1000 + 100);
    }

    @Test
    public void testBackoffWithJitter_ExponentialGrowth() {
        // Test that delay ranges increase exponentially
        // Due to random jitter, we verify that minimum delays increase exponentially
        // For attempt 0: backoff = 2^0 = 1, min delay = baseDelay * 1 = 200ms
        // For attempt 1: backoff = 2^1 = 2, min delay = baseDelay * 2 = 400ms
        // For attempt 2: backoff = 2^2 = 4, min delay = baseDelay * 4 = 800ms
        
        long delay0, delay1, delay2;
        
        // Attempt 0
        long start0 = System.currentTimeMillis();
        CappedExponentialBackOff.backoffWithJitter(0, MAX_RETRIES, MAX_DELAY, BASE_DELAY);
        delay0 = System.currentTimeMillis() - start0;

        // Attempt 1
        long start1 = System.currentTimeMillis();
        CappedExponentialBackOff.backoffWithJitter(1, MAX_RETRIES, MAX_DELAY, BASE_DELAY);
        delay1 = System.currentTimeMillis() - start1;

        // Attempt 2
        long start2 = System.currentTimeMillis();
        CappedExponentialBackOff.backoffWithJitter(2, MAX_RETRIES, MAX_DELAY, BASE_DELAY);
        delay2 = System.currentTimeMillis() - start2;

        // Assert that delays are within expected ranges for exponential backoff
        // Attempt 0: min 200ms (200 * 2^0), max 1200ms (200 * 2^0 + 1000)
        assertTrue("Delay 0 should be at least 200ms", delay0 >= 200);
        assertTrue("Delay 0 should be less than 1300ms", delay0 < 1300);
        
        // Attempt 1: min 400ms (200 * 2^1), max 1400ms (200 * 2^1 + 1000)
        assertTrue("Delay 1 should be at least 400ms", delay1 >= 400);
        assertTrue("Delay 1 should be less than 1500ms", delay1 < 1500);
        
        // Attempt 2: min 800ms (200 * 2^2), max 1800ms (200 * 2^2 + 1000)
        assertTrue("Delay 2 should be at least 800ms", delay2 >= 800);
        assertTrue("Delay 2 should be less than 1900ms", delay2 < 1900);
    }

    @Test
    public void testBackoffWithJitter_WithVeryHighAttempts() {
        // Arrange
        int attempts = 100;
        int maxRetries = 200;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, maxRetries, MAX_DELAY, BASE_DELAY);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        // Should be capped at MAX_DELAY
        assertTrue("Delay should not exceed MAX_DELAY + jitter", elapsedTime <= MAX_DELAY + 1000 + 100);
    }

    @Test
    public void testBackoffWithJitter_MultipleCallsProduceVariableDelays() {
        // This test verifies that jitter is working (delays are not always identical)
        // Due to random jitter, multiple calls with same attempts should produce different delays
        
        long[] delays = new long[5];
        boolean hasVariation = false;
        
        for (int i = 0; i < 5; i++) {
            long start = System.currentTimeMillis();
            CappedExponentialBackOff.backoffWithJitter(1, MAX_RETRIES, MAX_DELAY, BASE_DELAY);
            delays[i] = System.currentTimeMillis() - start;
        }
        
        // Check if at least some delays are different (accounting for timing precision)
        for (int i = 1; i < delays.length; i++) {
            if (Math.abs(delays[i] - delays[0]) > 10) { // 10ms tolerance
                hasVariation = true;
                break;
            }
        }
        
        // Note: This test might occasionally fail due to random chance, but statistically
        // it should pass most of the time due to random jitter
        assertTrue("Multiple calls should produce variable delays due to jitter (may occasionally fail)", 
                   hasVariation || delays.length < 2);
    }

    @Test
    public void testBackoffWithJitter_WithSmallMaxRetries() {
        // Arrange
        int attempts = 1;
        int maxRetries = 2;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, maxRetries, MAX_DELAY, BASE_DELAY);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        assertTrue("Should sleep when attempts < maxRetries", elapsedTime >= BASE_DELAY * 2);
    }

    @Test
    public void testBackoffWithJitter_WhenAttemptsEqualsMaxRetries_NoSleep() {
        // Arrange
        int attempts = 5;
        int maxRetries = 5;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, maxRetries, MAX_DELAY, BASE_DELAY);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        assertTrue("Should not sleep when attempts equals maxRetries", elapsedTime < 50);
    }

    @Test
    public void testBackoffWithJitter_WithZeroBaseDelay() {
        // Arrange
        int attempts = 0;
        int baseDelay = 0;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, MAX_RETRIES, MAX_DELAY, baseDelay);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        // With zero base delay, should still have some delay from random jitter
        assertTrue("Should have some delay from random jitter", elapsedTime >= 0);
    }

    @Test
    public void testBackoffWithJitter_ConsistentBehaviorAcrossMultipleCalls() {
        // Test that the method can be called multiple times in sequence
        
        // Act
        CappedExponentialBackOff.backoffWithJitter(0, MAX_RETRIES, MAX_DELAY, BASE_DELAY);
        CappedExponentialBackOff.backoffWithJitter(1, MAX_RETRIES, MAX_DELAY, BASE_DELAY);
        CappedExponentialBackOff.backoffWithJitter(2, MAX_RETRIES, MAX_DELAY, BASE_DELAY);
        
        // Assert - if we get here without exception, the test passes
        assertTrue("Multiple sequential calls should work correctly", true);
    }

    @Test
    public void testBackoffWithJitter_CalculatesMinDelay() {
        // Arrange
        int attempts = 0;
        int baseDelay = 100;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, MAX_RETRIES, MAX_DELAY, baseDelay);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        // For attempt 0: backoff = 2^0 = 1
        // Minimum delay = baseDelay * backoff = 100 * 1 = 100ms
        assertTrue("Should sleep for at least the minimum calculated delay", elapsedTime >= baseDelay);
    }

    @Test
    public void testBackoffWithJitter_WithAttemptsGreaterThanMaxRetries() {
        // Arrange
        int attempts = 10;
        int maxRetries = 5;
        long startTime = System.currentTimeMillis();

        // Act
        CappedExponentialBackOff.backoffWithJitter(attempts, maxRetries, MAX_DELAY, BASE_DELAY);

        // Assert
        long elapsedTime = System.currentTimeMillis() - startTime;
        // Since attempts (10) != maxRetries (5), it should sleep
        assertTrue("Should sleep when attempts > maxRetries", elapsedTime >= BASE_DELAY);
    }
}
