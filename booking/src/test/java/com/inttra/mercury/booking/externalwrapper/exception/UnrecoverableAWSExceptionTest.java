package com.inttra.mercury.booking.externalwrapper.exception;

import com.amazonaws.SdkClientException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UnrecoverableAWSExceptionTest {

    @Test
    void constructor_shouldSetMessageAndCause() {
        // Given
        String message = "AWS operation failed";
        SdkClientException cause = new SdkClientException("AWS error");

        // When
        UnrecoverableAWSException exception = new UnrecoverableAWSException(message, cause);

        // Then
        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isEqualTo(cause);
    }

    @Test
    void constructor_shouldHandleNullCause() {
        // Given
        String message = "AWS error";

        // When
        UnrecoverableAWSException exception = new UnrecoverableAWSException(message, null);

        // Then
        assertThat(exception).isNotNull();
        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isNull();
    }

    @Test
    void exception_shouldBeRuntimeException() {
        // Given
        UnrecoverableAWSException exception = new UnrecoverableAWSException("Test", new SdkClientException("Test"));

        // Then
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }
}
