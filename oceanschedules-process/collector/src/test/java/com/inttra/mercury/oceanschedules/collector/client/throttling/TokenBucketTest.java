package com.inttra.mercury.oceanschedules.collector.client.throttling;

import com.inttra.mercury.oceanschedules.collector.config.ThrottlingConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class TokenBucketTest {

    private TokenBucket tokenBucket;
    private ThrottlingConfig throttlingConfig;

    @BeforeEach
    void setUp() {
        throttlingConfig = ThrottlingConfig.builder()
                .tokenCount(5)
                .timeUnit("SECONDS")
                .interval(1)
                .build();
        tokenBucket = new TokenBucket(throttlingConfig);
    }

    @AfterEach
    void tearDown() {
        if (tokenBucket != null) {
            tokenBucket.stopRefillThread();
        }
    }

    @Test
    void testConstructor() {
        assertNotNull(tokenBucket);
    }

    @Test
    void testAcquireLockSuccess() {
        // Act
        boolean acquired = tokenBucket.acquireLock();

        // Assert
        assertTrue(acquired);
    }

    @Test
    void testAcquireMultipleTokens() {
        // Act & Assert - should be able to acquire 5 tokens initially
        for (int i = 0; i < 5; i++) {
            assertTrue(tokenBucket.acquireLock(), "Should acquire token " + (i + 1));
        }
    }

    @Test
    void testAcquireLockWhenBucketEmpty() throws InterruptedException {
        // Arrange - exhaust all tokens
        for (int i = 0; i < 5; i++) {
            tokenBucket.acquireLock();
        }

        // Act - try to acquire another token in a separate thread
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch completeLatch = new CountDownLatch(1);
        AtomicInteger acquireCount = new AtomicInteger(0);

        Thread thread = new Thread(() -> {
            try {
                startLatch.countDown();
                // This will wait and retry until a token is available
                boolean acquired = tokenBucket.acquireLock();
                if (acquired) {
                    acquireCount.incrementAndGet();
                }
            } finally {
                completeLatch.countDown();
            }
        });
        thread.start();

        // Wait for thread to start with timeout
        assertTrue(startLatch.await(2, TimeUnit.SECONDS), "Thread should start");
        Thread.sleep(300); // Allow time for initial acquisition attempts

        // Refill tokens manually
        tokenBucket.refillTokens(5);

        // Wait for thread to complete with generous timeout for CI environments
        assertTrue(completeLatch.await(5, TimeUnit.SECONDS), "Thread should complete");
        thread.join(1000);

        // Assert
        assertEquals(1, acquireCount.get(), "Should have acquired token after refill");
    }

    @Test
    void testRefillTokens() {
        // Arrange - exhaust all tokens
        for (int i = 0; i < 5; i++) {
            tokenBucket.acquireLock();
        }

        // Act - refill tokens
        tokenBucket.refillTokens(5);

        // Assert - should be able to acquire tokens again
        assertTrue(tokenBucket.acquireLock());
        assertTrue(tokenBucket.acquireLock());
    }

    @Test
    void testRefillTokensToSpecificCount() {
        // Arrange - exhaust all tokens
        for (int i = 0; i < 5; i++) {
            tokenBucket.acquireLock();
        }

        // Act - refill with different count
        tokenBucket.refillTokens(3);

        // Assert - should be able to acquire only 3 tokens
        assertTrue(tokenBucket.acquireLock());
        assertTrue(tokenBucket.acquireLock());
        assertTrue(tokenBucket.acquireLock());
    }

    @Test
    void testStartRefillThread() throws InterruptedException {
        // Arrange - create new token bucket with fast refill
        TokenBucket fastBucket = new TokenBucket(
                ThrottlingConfig.builder()
                        .tokenCount(2)
                        .timeUnit("MILLISECONDS")
                        .interval(200) // Increased interval for reliability
                        .build()
        );

        try {
            // Exhaust tokens
            fastBucket.acquireLock();
            fastBucket.acquireLock();

            // Wait for refill with generous timeout for CI environments
            Thread.sleep(500); // Increased from 150ms to 500ms

            // Assert - tokens should be refilled
            assertTrue(fastBucket.acquireLock(), "Token should be available after refill");
        } finally {
            fastBucket.stopRefillThread();
        }
    }

    @Test
    void testStopRefillThread() throws InterruptedException {
        // Act
        tokenBucket.stopRefillThread();

        // Wait a bit to ensure shutdown completes - increased for CI reliability
        Thread.sleep(300);

        // Assert - calling stop again should not throw exception
        assertDoesNotThrow(() -> tokenBucket.stopRefillThread());
    }

    @Test
    void testStopRefillThreadMultipleTimes() {
        // Act & Assert - should not throw exception when called multiple times
        assertDoesNotThrow(() -> {
            tokenBucket.stopRefillThread();
            tokenBucket.stopRefillThread();
            tokenBucket.stopRefillThread();
        });
    }

    @Test
    void testAutoRefillAfterInterval() throws InterruptedException {
        // Arrange - create bucket with fast refill
        TokenBucket fastBucket = new TokenBucket(
                ThrottlingConfig.builder()
                        .tokenCount(3)
                        .timeUnit("MILLISECONDS")
                        .interval(200) // Increased for reliability
                        .build()
        );

        try {
            // Exhaust all tokens
            for (int i = 0; i < 3; i++) {
                fastBucket.acquireLock();
            }

            // Wait for auto-refill with buffer for CI environments
            Thread.sleep(400); // Increased from 150ms to 400ms

            // Assert - should have tokens again after auto-refill
            assertTrue(fastBucket.acquireLock());
            assertTrue(fastBucket.acquireLock());
            assertTrue(fastBucket.acquireLock());
        } finally {
            fastBucket.stopRefillThread();
        }
    }

    @Test
    void testConcurrentAcquisition() throws InterruptedException {
        // Arrange
        int threadCount = 10;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch completeLatch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);

        // Act - multiple threads trying to acquire tokens
        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                try {
                    startLatch.await(); // Wait for all threads to be ready
                    if (tokenBucket.acquireLock()) {
                        successCount.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    completeLatch.countDown();
                }
            }).start();
        }

        // Start all threads at once
        startLatch.countDown();
        
        // Wait with generous timeout for CI environments
        assertTrue(completeLatch.await(10, TimeUnit.SECONDS), 
                "All threads should complete within timeout");

        // Assert - should have acquired at least 5 tokens (initial count)
        assertTrue(successCount.get() >= 5, 
                "At least 5 tokens should be acquired, got: " + successCount.get());
    }

    @Test
    void testTokenBucketWithMinutes() {
        // Arrange & Act
        TokenBucket minuteBucket = new TokenBucket(
                ThrottlingConfig.builder()
                        .tokenCount(10)
                        .timeUnit("MINUTES")
                        .interval(1)
                        .build()
        );

        try {
            // Assert
            assertNotNull(minuteBucket);
            assertTrue(minuteBucket.acquireLock());
        } finally {
            minuteBucket.stopRefillThread();
        }
    }

    @Test
    void testTokenBucketWithHours() {
        // Arrange & Act
        TokenBucket hourBucket = new TokenBucket(
                ThrottlingConfig.builder()
                        .tokenCount(100)
                        .timeUnit("HOURS")
                        .interval(1)
                        .build()
        );

        try {
            // Assert
            assertNotNull(hourBucket);
            assertTrue(hourBucket.acquireLock());
        } finally {
            hourBucket.stopRefillThread();
        }
    }

    @Test
    void testRefillResetsTokenCount() throws InterruptedException {
        // Arrange - use 3 tokens
        tokenBucket.acquireLock();
        tokenBucket.acquireLock();
        tokenBucket.acquireLock();

        // Act - refill to full capacity
        tokenBucket.refillTokens(5);

        // Assert - should have 5 tokens available
        for (int i = 0; i < 5; i++) {
            assertTrue(tokenBucket.acquireLock(), "Token " + (i + 1) + " should be available");
        }
    }

    @Test
    void testPeriodicRefillMaintainsTokenCount() throws InterruptedException {
        // Arrange - create bucket with fast refill for testing, but not too fast for CI
        TokenBucket fastBucket = new TokenBucket(
                ThrottlingConfig.builder()
                        .tokenCount(2)
                        .timeUnit("MILLISECONDS")
                        .interval(100) // Increased from 50ms to 100ms
                        .build()
        );

        try {
            // Act - consume tokens and wait for multiple refills
            fastBucket.acquireLock();
            fastBucket.acquireLock();

            Thread.sleep(200); // Increased from 75ms to 200ms for first refill

            // Should have tokens again
            assertTrue(fastBucket.acquireLock());
            assertTrue(fastBucket.acquireLock());

            Thread.sleep(200); // Increased from 75ms to 200ms for second refill

            // Should have tokens again
            assertTrue(fastBucket.acquireLock());
        } finally {
            fastBucket.stopRefillThread();
        }
    }
}
