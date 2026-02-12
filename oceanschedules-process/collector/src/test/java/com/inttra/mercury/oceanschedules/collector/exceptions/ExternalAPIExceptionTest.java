package com.inttra.mercury.oceanschedules.collector.exceptions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExternalAPIExceptionTest {

    @Test
    void testConstructorWithMessageThrowableAndHttpStatusCode() {
        // Arrange
        String errorMessage = "API call failed";
        Throwable cause = new RuntimeException("Network error");
        int httpStatusCode = 500;

        // Act
        ExternalAPIException exception = new ExternalAPIException(errorMessage, cause, httpStatusCode);

        // Assert
        assertEquals(errorMessage, exception.getMessage());
        assertEquals(cause, exception.getCause());
        assertEquals(httpStatusCode, exception.getHttpStatusCode());
    }

    @Test
    void testConstructorWithMessageOnly() {
        // Arrange
        String errorMessage = "API call failed";

        // Act
        ExternalAPIException exception = new ExternalAPIException(errorMessage);

        // Assert
        assertEquals(errorMessage, exception.getMessage());
        assertNull(exception.getCause());
        assertEquals(0, exception.getHttpStatusCode()); // default int value
    }

    @Test
    void testGetHttpStatusCode() {
        // Arrange
        ExternalAPIException exception = new ExternalAPIException("Error", new RuntimeException(), 404);

        // Act
        int statusCode = exception.getHttpStatusCode();

        // Assert
        assertEquals(404, statusCode);
    }

    @Test
    void testHttpStatusCode200() {
        // Arrange & Act
        ExternalAPIException exception = new ExternalAPIException("Success but treated as error", null, 200);

        // Assert
        assertEquals(200, exception.getHttpStatusCode());
    }

    @Test
    void testHttpStatusCode400() {
        // Arrange & Act
        ExternalAPIException exception = new ExternalAPIException("Bad Request", null, 400);

        // Assert
        assertEquals(400, exception.getHttpStatusCode());
    }

    @Test
    void testHttpStatusCode401() {
        // Arrange & Act
        ExternalAPIException exception = new ExternalAPIException("Unauthorized", null, 401);

        // Assert
        assertEquals(401, exception.getHttpStatusCode());
    }

    @Test
    void testHttpStatusCode403() {
        // Arrange & Act
        ExternalAPIException exception = new ExternalAPIException("Forbidden", null, 403);

        // Assert
        assertEquals(403, exception.getHttpStatusCode());
    }

    @Test
    void testHttpStatusCode404() {
        // Arrange & Act
        ExternalAPIException exception = new ExternalAPIException("Not Found", null, 404);

        // Assert
        assertEquals(404, exception.getHttpStatusCode());
    }

    @Test
    void testHttpStatusCode500() {
        // Arrange & Act
        ExternalAPIException exception = new ExternalAPIException("Internal Server Error", null, 500);

        // Assert
        assertEquals(500, exception.getHttpStatusCode());
    }

    @Test
    void testHttpStatusCode502() {
        // Arrange & Act
        ExternalAPIException exception = new ExternalAPIException("Bad Gateway", null, 502);

        // Assert
        assertEquals(502, exception.getHttpStatusCode());
    }

    @Test
    void testHttpStatusCode503() {
        // Arrange & Act
        ExternalAPIException exception = new ExternalAPIException("Service Unavailable", null, 503);

        // Assert
        assertEquals(503, exception.getHttpStatusCode());
    }

    @Test
    void testExceptionCanBeThrown() {
        // Assert
        assertThrows(ExternalAPIException.class, () -> {
            throw new ExternalAPIException("Test exception");
        });
    }

    @Test
    void testExceptionWithNullMessage() {
        // Act
        ExternalAPIException exception = new ExternalAPIException(null);

        // Assert
        assertNull(exception.getMessage());
    }

    @Test
    void testExceptionWithNullCause() {
        // Act
        ExternalAPIException exception = new ExternalAPIException("Error message", null, 500);

        // Assert
        assertNull(exception.getCause());
        assertEquals("Error message", exception.getMessage());
        assertEquals(500, exception.getHttpStatusCode());
    }

    @Test
    void testExceptionInheritanceFromRuntimeException() {
        // Arrange & Act
        ExternalAPIException exception = new ExternalAPIException("Error");

        // Assert
        assertTrue(exception instanceof RuntimeException);
    }

    @Test
    void testExceptionWithComplexCause() {
        // Arrange
        IllegalArgumentException rootCause = new IllegalArgumentException("Invalid argument");
        RuntimeException intermediateCause = new RuntimeException("Wrapped error", rootCause);
        
        // Act
        ExternalAPIException exception = new ExternalAPIException("API Error", intermediateCause, 500);

        // Assert
        assertEquals("API Error", exception.getMessage());
        assertEquals(intermediateCause, exception.getCause());
        assertEquals(rootCause, exception.getCause().getCause());
        assertEquals(500, exception.getHttpStatusCode());
    }

    @Test
    void testMultipleExceptionsWithDifferentStatusCodes() {
        // Arrange & Act
        ExternalAPIException exception1 = new ExternalAPIException("Error 1", null, 400);
        ExternalAPIException exception2 = new ExternalAPIException("Error 2", null, 404);
        ExternalAPIException exception3 = new ExternalAPIException("Error 3", null, 500);

        // Assert
        assertEquals(400, exception1.getHttpStatusCode());
        assertEquals(404, exception2.getHttpStatusCode());
        assertEquals(500, exception3.getHttpStatusCode());
        assertNotEquals(exception1.getHttpStatusCode(), exception2.getHttpStatusCode());
    }

    @Test
    void testExceptionMessageAndCausePreserved() {
        // Arrange
        String message = "Connection timeout";
        RuntimeException cause = new RuntimeException("Socket timeout");
        int statusCode = 504;

        // Act
        ExternalAPIException exception = new ExternalAPIException(message, cause, statusCode);

        // Assert
        assertEquals(message, exception.getMessage());
        assertSame(cause, exception.getCause());
        assertEquals(statusCode, exception.getHttpStatusCode());
    }
}
