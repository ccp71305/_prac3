package com.inttra.mercury.booking.externalwrapper;

import com.github.rholder.retry.Retryer;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class ExternalCallWrapperTest {

    @Mock
    private Retryer<Object> mockRetryer;

    private ExternalCallSettings settings;

    @BeforeEach
    void setUp() {
        settings = ExternalCallSettings.builder()
                .hystrixCommandKey("testCommand")
                .hystrixGroupKey("testGroup")
                .retryableExceptions(new Class[]{InternalServerErrorException.class})
                .ignorableExceptions(new Class[]{NotFoundException.class})
                .maxAttempts(3)
                .executionTimeout(5000)
                .recoverable(false)
                .build();
    }

    @Test
    void constructor_shouldCreateWrapper() {
        // When
        ExternalCallWrapper<Object> wrapper = new ExternalCallWrapper<>(mockRetryer, settings);

        // Then
        assertThat(wrapper).isNotNull();
    }

    @Test
    void constructor_shouldAcceptDifferentSettings() {
        // Given
        ExternalCallSettings recoverableSettings = ExternalCallSettings.builder()
                .hystrixCommandKey("cmd")
                .hystrixGroupKey("group")
                .retryableExceptions(new Class[]{RuntimeException.class})
                .ignorableExceptions(new Class[]{})
                .maxAttempts(5)
                .executionTimeout(10000)
                .recoverable(true)
                .build();

        // When
        ExternalCallWrapper<Object> wrapper = new ExternalCallWrapper<>(mockRetryer, recoverableSettings);

        // Then
        assertThat(wrapper).isNotNull();
    }

    @Test
    void constructor_shouldAcceptEmptyExceptionArrays() {
        // Given
        ExternalCallSettings emptySettings = ExternalCallSettings.builder()
                .hystrixCommandKey("cmd")
                .hystrixGroupKey("group")
                .retryableExceptions(new Class[]{})
                .ignorableExceptions(new Class[]{})
                .maxAttempts(1)
                .executionTimeout(1000)
                .recoverable(false)
                .build();

        // When
        ExternalCallWrapper<Object> wrapper = new ExternalCallWrapper<>(mockRetryer, emptySettings);

        // Then
        assertThat(wrapper).isNotNull();
    }
}

