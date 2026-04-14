package com.inttra.mercury.booking.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for BookingMessagingModule.
 * Validates constructor validation and configuration.
 */
public class BookingMessagingModuleTest {

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        @DisplayName("should throw when bookingConfig is null")
        public void constructor_nullConfig_throws() {
            assertThatThrownBy(() -> new BookingMessagingModule(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("bookingConfig must not be null");
        }

        @Test
        @DisplayName("should create module with valid config")
        public void constructor_validConfig_creates() {
            BookingConfig config = mock(BookingConfig.class);
            AppianWayConfig awConfig = new AppianWayConfig();
            awConfig.setSnsTopicARN("arn:aws:sns:us-east-1:123456789:topic");
            when(config.getAppianWayConfig()).thenReturn(awConfig);

            BookingMessagingModule module = new BookingMessagingModule(config);

            assertThat(module).isNotNull();
        }
    }

    @Nested
    @DisplayName("provideNotificationService validation")
    class NotificationServiceValidationTests {

        @Test
        @DisplayName("should throw when SNS topic ARN is null")
        public void provideNotificationService_nullTopicArn_throws() {
            BookingConfig config = mock(BookingConfig.class);
            AppianWayConfig awConfig = new AppianWayConfig();
            awConfig.setSnsTopicARN(null);
            when(config.getAppianWayConfig()).thenReturn(awConfig);

            BookingMessagingModule module = new BookingMessagingModule(config);

            assertThatThrownBy(() -> module.provideNotificationService())
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Booking event topic ARN is not configured");
        }

        @Test
        @DisplayName("should throw when SNS topic ARN is empty")
        public void provideNotificationService_emptyTopicArn_throws() {
            BookingConfig config = mock(BookingConfig.class);
            AppianWayConfig awConfig = new AppianWayConfig();
            awConfig.setSnsTopicARN("");
            when(config.getAppianWayConfig()).thenReturn(awConfig);

            BookingMessagingModule module = new BookingMessagingModule(config);

            assertThatThrownBy(() -> module.provideNotificationService())
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Booking event topic ARN is not configured");
        }

        @Test
        @DisplayName("should throw when SNS topic ARN is whitespace only")
        public void provideNotificationService_whitespaceTopicArn_throws() {
            BookingConfig config = mock(BookingConfig.class);
            AppianWayConfig awConfig = new AppianWayConfig();
            awConfig.setSnsTopicARN("   ");
            when(config.getAppianWayConfig()).thenReturn(awConfig);

            BookingMessagingModule module = new BookingMessagingModule(config);

            assertThatThrownBy(() -> module.provideNotificationService())
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Booking event topic ARN is not configured");
        }
    }
}
