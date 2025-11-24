package com.inttra.mercury.booking.externalwrapper.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RecoverableExceptionTest {

    @Test
    void constructor_shouldSetMessageAndCause() {
        // Given
        String message = "Recoverable error occurred";
        Throwable cause = new RuntimeException("Underlying cause");

        // When
        RecoverableException exception = new RecoverableException(message, cause);

        // Then
        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isEqualTo(cause);
    }

    @Test
    void constructor_shouldHandleNullCause() {
        // Given
        String message = "Recoverable error";

        // When
        RecoverableException exception = new RecoverableException(message, null);

        // Then
        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isNull();
    }

    @Test
    void exception_shouldBeRuntimeException() {
        // Given
        RecoverableException exception = new RecoverableException("Test", new Exception());

        // Then
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }
}
