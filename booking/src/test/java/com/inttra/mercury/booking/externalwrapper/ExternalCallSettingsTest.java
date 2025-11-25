package com.inttra.mercury.booking.externalwrapper;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExternalCallSettingsTest {

    @Test
    void builder_shouldCreateSettingsWithAllFields() {
        // Given
        String hystrixCommandKey = "testCommand";
        String hystrixGroupKey = "testGroup";
        Class<? extends Throwable>[] retryableExceptions = new Class[]{RuntimeException.class};
        Class<? extends Throwable>[] ignorableExceptions = new Class[]{IllegalArgumentException.class};
        int maxAttempts = 5;
        int executionTimeout = 3000;
        boolean recoverable = true;

        // When
        ExternalCallSettings settings = ExternalCallSettings.builder()
                .hystrixCommandKey(hystrixCommandKey)
                .hystrixGroupKey(hystrixGroupKey)
                .retryableExceptions(retryableExceptions)
                .ignorableExceptions(ignorableExceptions)
                .maxAttempts(maxAttempts)
                .executionTimeout(executionTimeout)
                .recoverable(recoverable)
                .build();

        // Then
        assertThat(settings).isNotNull();
        assertThat(settings.getHystrixCommandKey()).isEqualTo(hystrixCommandKey);
        assertThat(settings.getHystrixGroupKey()).isEqualTo(hystrixGroupKey);
        assertThat(settings.getRetryableExceptions()).isEqualTo(retryableExceptions);
        assertThat(settings.getIgnorableExceptions()).isEqualTo(ignorableExceptions);
        assertThat(settings.getMaxAttempts()).isEqualTo(maxAttempts);
        assertThat(settings.getExecutionTimeout()).isEqualTo(executionTimeout);
        assertThat(settings.isRecoverable()).isEqualTo(recoverable);
    }

    @Test
    void getTargetName_shouldReturnFormattedString() {
        // Given
        ExternalCallSettings settings = ExternalCallSettings.builder()
                .hystrixCommandKey("myCommand")
                .hystrixGroupKey("myGroup")
                .retryableExceptions(new Class[]{})
                .ignorableExceptions(new Class[]{})
                .maxAttempts(3)
                .executionTimeout(1000)
                .recoverable(false)
                .build();

        // When
        String targetName = settings.getTargetName();

        // Then
        assertThat(targetName).isEqualTo("myGroup#myCommand");
    }

    @Test
    void builder_shouldHandleEmptyExceptionArrays() {
        // Given
        Class<? extends Throwable>[] emptyExceptions = new Class[]{};

        // When
        ExternalCallSettings settings = ExternalCallSettings.builder()
                .hystrixCommandKey("command")
                .hystrixGroupKey("group")
                .retryableExceptions(emptyExceptions)
                .ignorableExceptions(emptyExceptions)
                .maxAttempts(1)
                .executionTimeout(500)
                .recoverable(true)
                .build();

        // Then
        assertThat(settings.getRetryableExceptions()).isEmpty();
        assertThat(settings.getIgnorableExceptions()).isEmpty();
    }

    @Test
    void builder_shouldHandleZeroValues() {
        // When
        ExternalCallSettings settings = ExternalCallSettings.builder()
                .hystrixCommandKey("command")
                .hystrixGroupKey("group")
                .retryableExceptions(new Class[]{})
                .ignorableExceptions(new Class[]{})
                .maxAttempts(0)
                .executionTimeout(0)
                .recoverable(false)
                .build();

        // Then
        assertThat(settings.getMaxAttempts()).isEqualTo(0);
        assertThat(settings.getExecutionTimeout()).isEqualTo(0);
        assertThat(settings.isRecoverable()).isFalse();
    }
}
