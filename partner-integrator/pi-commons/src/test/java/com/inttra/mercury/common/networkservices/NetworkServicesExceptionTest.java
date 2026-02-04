package com.inttra.mercury.common.networkservices;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetworkServicesExceptionTest {

    private static final String ERROR_MESSAGE = "Network service error occurred";

    @Test
    void testDefaultConstructor_ShouldCreateExceptionWithNullMessage() {
        // When
        NetworkServicesException exception = new NetworkServicesException();

        // Then
        assertNotNull(exception);
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testMessageConstructor_ShouldCreateExceptionWithMessage() {
        // When
        NetworkServicesException exception = new NetworkServicesException(ERROR_MESSAGE);

        // Then
        assertNotNull(exception);
        assertEquals(ERROR_MESSAGE, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void testMessageAndCauseConstructor_ShouldCreateExceptionWithBoth() {
        // Given
        Throwable cause = new RuntimeException("Root cause");

        // When
        NetworkServicesException exception = new NetworkServicesException(ERROR_MESSAGE, cause);

        // Then
        assertNotNull(exception);
        assertEquals(ERROR_MESSAGE, exception.getMessage());
        assertSame(cause, exception.getCause());
    }

    @Test
    void testCauseConstructor_ShouldCreateExceptionWithCause() {
        // Given
        Throwable cause = new IllegalStateException("Root cause");

        // When
        NetworkServicesException exception = new NetworkServicesException(cause);

        // Then
        assertNotNull(exception);
        assertSame(cause, exception.getCause());
        assertTrue(exception.getMessage().contains("Root cause"));
    }

    @Test
    void testProtectedConstructor_WithSuppressionEnabled_ShouldAllowSuppressedExceptions() {
        // Given
        Throwable cause = new RuntimeException("Root cause");

        // When
        NetworkServicesException exception = new NetworkServicesException(ERROR_MESSAGE, cause, true, true);

        // Then
        assertNotNull(exception);
        assertEquals(ERROR_MESSAGE, exception.getMessage());
        assertSame(cause, exception.getCause());
        assertTrue(exception.getStackTrace().length > 0);
    }

    @Test
    void testProtectedConstructor_WithWritableStackTraceDisabled_ShouldHaveEmptyStackTrace() {
        // Given
        Throwable cause = new RuntimeException("Root cause");

        // When
        NetworkServicesException exception = new NetworkServicesException(ERROR_MESSAGE, cause, false, false);

        // Then
        assertNotNull(exception);
        assertEquals(ERROR_MESSAGE, exception.getMessage());
        assertSame(cause, exception.getCause());
        assertEquals(0, exception.getStackTrace().length);
    }

    @Test
    void testExceptionIsRuntimeException() {
        // When
        NetworkServicesException exception = new NetworkServicesException();

        // Then
        assertTrue(exception instanceof RuntimeException);
    }

    @Test
    void testMessageConstructor_WithNullMessage_ShouldAcceptNull() {
        // When
        NetworkServicesException exception = new NetworkServicesException((String) null);

        // Then
        assertNotNull(exception);
        assertNull(exception.getMessage());
    }

    @Test
    void testCauseConstructor_WithNullCause_ShouldAcceptNull() {
        // When
        NetworkServicesException exception = new NetworkServicesException((Throwable) null);

        // Then
        assertNotNull(exception);
        assertNull(exception.getCause());
        assertNull(exception.getMessage());
    }

    @Test
    void testMessageAndCauseConstructor_WithNullValues_ShouldAcceptNulls() {
        // When
        NetworkServicesException exception = new NetworkServicesException(null, null);

        // Then
        assertNotNull(exception);
        assertNull(exception.getMessage());
        assertNull(exception.getCause());
    }
}
