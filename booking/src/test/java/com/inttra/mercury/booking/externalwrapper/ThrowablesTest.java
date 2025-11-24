package com.inttra.mercury.booking.externalwrapper;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ThrowablesTest {

    @Test
    void wrap_shouldWrapThrowableInExceptionWrapper() {
        // Given
        RuntimeException originalException = new RuntimeException("Original error");

        // When
        Exception wrappedException = Throwables.wrap(originalException);

        // Then
        assertThat(wrappedException).isInstanceOf(Throwables.ExceptionWrapper.class);
        assertThat(wrappedException.getCause()).isEqualTo(originalException);
    }

    @Test
    void unwrap_shouldReturnOriginalThrowableWhenWrapped() {
        // Given
        RuntimeException originalException = new RuntimeException("Original error");
        Exception wrappedException = Throwables.wrap(originalException);

        // When
        Throwable unwrappedException = Throwables.unwrap(wrappedException);

        // Then
        assertThat(unwrappedException).isEqualTo(originalException);
    }

    @Test
    void unwrap_shouldReturnSameThrowableWhenNotWrapped() {
        // Given
        RuntimeException originalException = new RuntimeException("Original error");

        // When
        Throwable result = Throwables.unwrap(originalException);

        // Then
        assertThat(result).isEqualTo(originalException);
    }

    @Test
    void unwrap_shouldHandleMultipleLevelsOfWrapping() {
        // Given
        RuntimeException originalException = new RuntimeException("Original error");
        Exception wrappedOnce = Throwables.wrap(originalException);
        Exception wrappedTwice = new Exception(wrappedOnce);

        // When
        Throwable unwrapped = Throwables.unwrap(wrappedTwice);

        // Then
        assertThat(unwrapped).isEqualTo(originalException);
    }

    @Test
    void unwrap_shouldReturnThrowableWhenCauseIsNull() {
        // Given
        RuntimeException exceptionWithoutCause = new RuntimeException("No cause");

        // When
        Throwable result = Throwables.unwrap(exceptionWithoutCause);

        // Then
        assertThat(result).isEqualTo(exceptionWithoutCause);
    }

    @Test
    void unwrap_shouldHandleNestedExceptionWrappers() {
        // Given
        RuntimeException original = new RuntimeException("Original");
        Exception wrapped1 = Throwables.wrap(original);
        Exception wrapped2 = Throwables.wrap(wrapped1);

        // When
        Throwable unwrapped = Throwables.unwrap(wrapped2);

        // Then - unwrap should peel off ExceptionWrapper layers
        assertThat(unwrapped).isInstanceOf(Throwables.ExceptionWrapper.class);
        assertThat(unwrapped.getCause()).isEqualTo(original);
    }
}
