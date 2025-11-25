package com.inttra.mercury.booking.externalwrapper;

import com.github.rholder.retry.Retryer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ExternalCallWrapperFactoryTest {

    private ExternalCallWrapperFactory<Object> factory;

    @BeforeEach
    void setUp() {
        factory = new ExternalCallWrapperFactory<>();
    }

    @Test
    void createRetryer_shouldCreateWrapperWithSettings() {
        // Given
        ExternalCallSettings settings = ExternalCallSettings.builder()
                .hystrixCommandKey("testCommand")
                .hystrixGroupKey("testGroup")
                .retryableExceptions(new Class[]{RuntimeException.class})
                .ignorableExceptions(new Class[]{IllegalArgumentException.class})
                .maxAttempts(3)
                .executionTimeout(5000)
                .recoverable(true)
                .build();

        // When
        ExternalCallWrapper<Object> wrapper = factory.createRetryer(settings);

        // Then
        assertThat(wrapper).isNotNull();
    }

    @Test
    void createRetryer_shouldHandleZeroMaxAttempts() {
        // Given
        ExternalCallSettings settings = ExternalCallSettings.builder()
                .hystrixCommandKey("testCommand")
                .hystrixGroupKey("testGroup")
                .retryableExceptions(new Class[]{RuntimeException.class})
                .ignorableExceptions(new Class[]{})
                .maxAttempts(0)
                .executionTimeout(5000)
                .recoverable(false)
                .build();

        // When
        ExternalCallWrapper<Object> wrapper = factory.createRetryer(settings);

        // Then
        assertThat(wrapper).isNotNull();
    }

    @Test
    void createRetryer_shouldHandleZeroExecutionTimeout() {
        // Given
        ExternalCallSettings settings = ExternalCallSettings.builder()
                .hystrixCommandKey("testCommand")
                .hystrixGroupKey("testGroup")
                .retryableExceptions(new Class[]{RuntimeException.class})
                .ignorableExceptions(new Class[]{})
                .maxAttempts(3)
                .executionTimeout(0)
                .recoverable(false)
                .build();

        // When
        ExternalCallWrapper<Object> wrapper = factory.createRetryer(settings);

        // Then
        assertThat(wrapper).isNotNull();
    }

    @Test
    void createRetryer_shouldHandleNegativeExecutionTimeout() {
        // Given
        ExternalCallSettings settings = ExternalCallSettings.builder()
                .hystrixCommandKey("testCommand")
                .hystrixGroupKey("testGroup")
                .retryableExceptions(new Class[]{RuntimeException.class})
                .ignorableExceptions(new Class[]{})
                .maxAttempts(3)
                .executionTimeout(-1)
                .recoverable(false)
                .build();

        // When
        ExternalCallWrapper<Object> wrapper = factory.createRetryer(settings);

        // Then
        assertThat(wrapper).isNotNull();
    }

    @Test
    void createRetryer_shouldHandleMultipleRetryableExceptions() {
        // Given
        ExternalCallSettings settings = ExternalCallSettings.builder()
                .hystrixCommandKey("testCommand")
                .hystrixGroupKey("testGroup")
                .retryableExceptions(new Class[]{
                        RuntimeException.class,
                        IllegalStateException.class,
                        IllegalArgumentException.class
                })
                .ignorableExceptions(new Class[]{})
                .maxAttempts(5)
                .executionTimeout(10000)
                .recoverable(true)
                .build();

        // When
        ExternalCallWrapper<Object> wrapper = factory.createRetryer(settings);

        // Then
        assertThat(wrapper).isNotNull();
    }

    @Test
    void createRetryer_shouldHandleEmptyRetryableExceptions() {
        // Given
        ExternalCallSettings settings = ExternalCallSettings.builder()
                .hystrixCommandKey("testCommand")
                .hystrixGroupKey("testGroup")
                .retryableExceptions(new Class[]{})
                .ignorableExceptions(new Class[]{})
                .maxAttempts(1)
                .executionTimeout(1000)
                .recoverable(false)
                .build();

        // When
        ExternalCallWrapper<Object> wrapper = factory.createRetryer(settings);

        // Then
        assertThat(wrapper).isNotNull();
    }

    @Test
    void createRetryer_shouldHandleBothMaxAttemptsAndTimeout() {
        // Given
        ExternalCallSettings settings = ExternalCallSettings.builder()
                .hystrixCommandKey("testCommand")
                .hystrixGroupKey("testGroup")
                .retryableExceptions(new Class[]{RuntimeException.class})
                .ignorableExceptions(new Class[]{})
                .maxAttempts(5)
                .executionTimeout(10000)
                .recoverable(true)
                .build();

        // When
        ExternalCallWrapper<Object> wrapper = factory.createRetryer(settings);

        // Then
        assertThat(wrapper).isNotNull();
    }
}
