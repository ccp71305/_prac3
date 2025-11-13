package com.inttra.mercury.utils.email;

import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.api.MailContent;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("EmailClient")
class EmailClientTest {

    private ApplicationConfiguration applicationConfiguration;
    private EmailService emailService;
    private EmailClient emailClient;

    @BeforeEach
    void setUp() {
        applicationConfiguration = mock(ApplicationConfiguration.class);
        MailConfig mailConfig = mock(MailConfig.class);
        when(applicationConfiguration.getMailConfig()).thenReturn(mailConfig);
        when(mailConfig.getSenderEmailAddress()).thenReturn("noreply@example.com");

        emailService = mock(EmailService.class);
        emailClient = new EmailClient(applicationConfiguration, emailService);
    }

    @Nested
    @DisplayName("constructor validations")
    class ConstructorTests {
        @Test
        void shouldThrowWhenApplicationConfigurationNull() {
            assertThatThrownBy(() -> new EmailClient(null, emailService))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("applicationConfiguration must not be null");
        }

        @Test
        void shouldThrowWhenEmailServiceNull() {
            assertThatThrownBy(() -> new EmailClient(applicationConfiguration, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("emailService must not be null");
        }
    }

    @Nested
    @DisplayName("sendClientSetupMail")
    class SendClientSetupMailTests {

        @Test
        void shouldNotSendWhenToIsNull() {
            emailClient.sendClientSetupMail(null, "body");
            verify(emailService, times(0)).sendEmail(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyList(), org.mockito.ArgumentMatchers.any(MailContent.class));
        }

        @Test
        void shouldNotSendWhenToIsEmpty() {
            emailClient.sendClientSetupMail("   ", "body");
            verify(emailService, times(0)).sendEmail(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyList(), org.mockito.ArgumentMatchers.any(MailContent.class));
        }

        @Test
        void shouldNotSendWhenMessageIsNull() {
            emailClient.sendClientSetupMail("a@b.com", null);
            verify(emailService, times(0)).sendEmail(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyList(), org.mockito.ArgumentMatchers.any(MailContent.class));
        }

        @Test
        void shouldNotSendWhenMessageIsEmpty() {
            emailClient.sendClientSetupMail("a@b.com", "   ");
            verify(emailService, times(0)).sendEmail(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyList(), org.mockito.ArgumentMatchers.any(MailContent.class));
        }

        @Test
        void shouldSendEmail() {
            emailClient.sendClientSetupMail("user@example.com", "Welcome!");

            ArgumentCaptor<String> fromCaptor = ArgumentCaptor.forClass(String.class);
            ArgumentCaptor<java.util.List> toCaptor = ArgumentCaptor.forClass(java.util.List.class);
            ArgumentCaptor<MailContent> contentCaptor = ArgumentCaptor.forClass(MailContent.class);

            verify(emailService, times(1)).sendEmail(fromCaptor.capture(), toCaptor.capture(), contentCaptor.capture());

            assertThat(fromCaptor.getValue()).isEqualTo("noreply@example.com");
            assertThat(toCaptor.getValue()).containsExactly("user@example.com");
            MailContent content = contentCaptor.getValue();
            assertThat(content.getSubject()).isEqualTo("INTTRA API Setup");
            assertThat(content.getHtmlBody()).isEqualTo("Welcome!");
            assertThat(content.getTextBody()).isNull();
            assertThat(content.getAttachments()).isEmpty();
        }

        @Test
        void shouldLogAndNotThrowWhenEmailServiceThrows() {
            doThrow(new RuntimeException("SES down")).when(emailService).sendEmail(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyList(), org.mockito.ArgumentMatchers.any(MailContent.class));

            // ensure no exception is propagated
            emailClient.sendClientSetupMail("user@example.com", "Welcome!");
        }
    }
}
