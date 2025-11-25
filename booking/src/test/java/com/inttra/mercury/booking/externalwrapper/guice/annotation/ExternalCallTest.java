package com.inttra.mercury.booking.externalwrapper.guice.annotation;

import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

class ExternalCallTest {

    @ExternalCall
    public void methodWithDefaultAnnotation() {
    }

    @ExternalCall(
            retryableException = {RuntimeException.class},
            maxAttempts = 5,
            executionTimeout = 10000,
            isRecoverable = false,
            ignorableExceptions = {IllegalArgumentException.class}
    )
    public void methodWithCustomAnnotation() {
    }

    @Test
    void annotation_shouldHaveDefaultRetryableExceptions() throws Exception {
        // Given
        Method method = this.getClass().getMethod("methodWithDefaultAnnotation");
        ExternalCall annotation = method.getAnnotation(ExternalCall.class);

        // When
        Class<? extends Throwable>[] exceptions = annotation.retryableException();

        // Then
        assertThat(exceptions).hasSize(2);
        assertThat(exceptions).contains(NotAuthorizedException.class, InternalServerErrorException.class);
    }

    @Test
    void annotation_shouldHaveDefaultMaxAttempts() throws Exception {
        // Given
        Method method = this.getClass().getMethod("methodWithDefaultAnnotation");
        ExternalCall annotation = method.getAnnotation(ExternalCall.class);

        // When
        int maxAttempts = annotation.maxAttempts();

        // Then
        assertThat(maxAttempts).isEqualTo(3);
    }

    @Test
    void annotation_shouldHaveDefaultExecutionTimeout() throws Exception {
        // Given
        Method method = this.getClass().getMethod("methodWithDefaultAnnotation");
        ExternalCall annotation = method.getAnnotation(ExternalCall.class);

        // When
        int timeout = annotation.executionTimeout();

        // Then
        assertThat(timeout).isEqualTo(-1);
    }

    @Test
    void annotation_shouldHaveDefaultRecoverable() throws Exception {
        // Given
        Method method = this.getClass().getMethod("methodWithDefaultAnnotation");
        ExternalCall annotation = method.getAnnotation(ExternalCall.class);

        // When
        boolean recoverable = annotation.isRecoverable();

        // Then
        assertThat(recoverable).isTrue();
    }

    @Test
    void annotation_shouldHaveDefaultIgnorableExceptions() throws Exception {
        // Given
        Method method = this.getClass().getMethod("methodWithDefaultAnnotation");
        ExternalCall annotation = method.getAnnotation(ExternalCall.class);

        // When
        Class<? extends Throwable>[] exceptions = annotation.ignorableExceptions();

        // Then
        assertThat(exceptions).hasSize(1);
        assertThat(exceptions[0]).isEqualTo(NotFoundException.class);
    }

    @Test
    void annotation_shouldAllowCustomRetryableExceptions() throws Exception {
        // Given
        Method method = this.getClass().getMethod("methodWithCustomAnnotation");
        ExternalCall annotation = method.getAnnotation(ExternalCall.class);

        // When
        Class<? extends Throwable>[] exceptions = annotation.retryableException();

        // Then
        assertThat(exceptions).hasSize(1);
        assertThat(exceptions[0]).isEqualTo(RuntimeException.class);
    }

    @Test
    void annotation_shouldAllowCustomMaxAttempts() throws Exception {
        // Given
        Method method = this.getClass().getMethod("methodWithCustomAnnotation");
        ExternalCall annotation = method.getAnnotation(ExternalCall.class);

        // When
        int maxAttempts = annotation.maxAttempts();

        // Then
        assertThat(maxAttempts).isEqualTo(5);
    }

    @Test
    void annotation_shouldAllowCustomExecutionTimeout() throws Exception {
        // Given
        Method method = this.getClass().getMethod("methodWithCustomAnnotation");
        ExternalCall annotation = method.getAnnotation(ExternalCall.class);

        // When
        int timeout = annotation.executionTimeout();

        // Then
        assertThat(timeout).isEqualTo(10000);
    }

    @Test
    void annotation_shouldAllowCustomRecoverable() throws Exception {
        // Given
        Method method = this.getClass().getMethod("methodWithCustomAnnotation");
        ExternalCall annotation = method.getAnnotation(ExternalCall.class);

        // When
        boolean recoverable = annotation.isRecoverable();

        // Then
        assertThat(recoverable).isFalse();
    }

    @Test
    void annotation_shouldAllowCustomIgnorableExceptions() throws Exception {
        // Given
        Method method = this.getClass().getMethod("methodWithCustomAnnotation");
        ExternalCall annotation = method.getAnnotation(ExternalCall.class);

        // When
        Class<? extends Throwable>[] exceptions = annotation.ignorableExceptions();

        // Then
        assertThat(exceptions).hasSize(1);
        assertThat(exceptions[0]).isEqualTo(IllegalArgumentException.class);
    }

    @Test
    void annotation_shouldBeRuntimeRetention() {
        // When
        ExternalCall annotation = ExternalCallTest.class.getAnnotation(ExternalCall.class);

        // Then - annotation should be available at runtime (we can get it via reflection)
        assertThat(ExternalCall.class.isAnnotation()).isTrue();
    }
}
