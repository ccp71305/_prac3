package com.inttra.mercury.shippinginstruction.lambda;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RetryTest {

    @Test
    @DisplayName("Retries until success")
    void testRetriesUntilSuccess() {
        AtomicInteger counter = new AtomicInteger(0);
        Function<Integer, String> func = i -> {
            if (counter.getAndIncrement() < 2) throw new RuntimeException("fail");
            return "success";
        };
        Retry<Integer, String> retry = new Retry<>(5, func);
        String result = retry.apply(1);
        assertEquals("success", result);
        assertTrue(counter.get() >= 3);
    }

    @Test
    @DisplayName("Throws after max retries")
    void testThrowsAfterMaxRetries() {
        Function<Integer, String> func = i -> { throw new RuntimeException("fail"); };
        Retry<Integer, String> retry = new Retry<>(3, func);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> retry.apply(1));
        assertTrue(ex.getMessage().contains("Failed to execute after 3 retries"));
    }

    @Test
    @DisplayName("No retry needed if success on first try")
    void testNoRetryNeeded() {
        Function<Integer, String> func = i -> "ok";
        Retry<Integer, String> retry = new Retry<>(2, func);
        assertEquals("ok", retry.apply(1));
    }

    @Test
    @DisplayName("InterruptedException is handled")
    void testInterruptedExceptionHandled() {
        Function<Integer, String> func = i -> { throw new RuntimeException("fail"); };
        Thread.currentThread().interrupt();
        Retry<Integer, String> retry = new Retry<>(2, func);
        try {
            assertThrows(IllegalStateException.class, () -> retry.apply(1));
        } finally {
            // Clear interrupt status for other tests
            Thread.interrupted();
        }
    }
}
