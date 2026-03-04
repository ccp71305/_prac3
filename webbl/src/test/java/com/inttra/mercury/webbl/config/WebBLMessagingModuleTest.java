package com.inttra.mercury.webbl.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link WebBLMessagingModule}.
 */
@DisplayName("WebBLMessagingModule Unit Tests")
class WebBLMessagingModuleTest {

    private WebBLConfig config;

    @BeforeEach
    void setUp() {
        config = mock(WebBLConfig.class);
        when(config.getSnsEventTopicArn()).thenReturn("arn:aws:sns:us-east-1:123456789:test-topic");
    }

    @Test
    @DisplayName("should create module with valid config")
    void shouldCreateModuleWithValidConfig() {
        final WebBLMessagingModule module = new WebBLMessagingModule(config);
        assertThat(module).isNotNull();
    }

    @Test
    @DisplayName("should throw when config is null")
    void shouldThrowWhenConfigIsNull() {
        assertThatThrownBy(() -> new WebBLMessagingModule(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("config must not be null");
    }

    @Nested
    @DisplayName("NotificationService Validation")
    class NotificationServiceValidation {

        @Test
        @DisplayName("should throw when SNS topic ARN is null")
        void shouldThrowWhenTopicArnIsNull() {
            when(config.getSnsEventTopicArn()).thenReturn(null);
            final WebBLMessagingModule module = new WebBLMessagingModule(config);

            assertThatThrownBy(module::provideNotificationService)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("WebBL SNS event topic ARN is not configured");
        }

        @Test
        @DisplayName("should throw when SNS topic ARN is blank")
        void shouldThrowWhenTopicArnIsBlank() {
            when(config.getSnsEventTopicArn()).thenReturn("   ");
            final WebBLMessagingModule module = new WebBLMessagingModule(config);

            assertThatThrownBy(module::provideNotificationService)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("WebBL SNS event topic ARN is not configured");
        }
    }
}
