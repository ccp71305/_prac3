package com.inttra.mercury.booking.externalwrapper.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExternalCallExecutionExceptionTest {

    @Test
    void constructor_shouldSetMessageAndCause() {
        // Given
        String message = "Test error message";
        Throwable cause = new RuntimeException("Root cause");

        // When
        ExternalCallExecutionException exception = new ExternalCallExecutionException(message, cause);

        // Then
        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isEqualTo(cause);
    }

    @Test
    void constructor_shouldHandleNullCause() {
        // Given
        String message = "Test error message";

        // When
        ExternalCallExecutionException exception = new ExternalCallExecutionException(message, null);

        // Then
        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isNull();
    }

    @Test
    void exception_shouldBeRuntimeException() {
        // Given
        ExternalCallExecutionException exception = new ExternalCallExecutionException("Test", new Exception());

        // Then
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }
}
