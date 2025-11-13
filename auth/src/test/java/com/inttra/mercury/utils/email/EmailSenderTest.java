package com.inttra.mercury.utils.email;

import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.doThrow;

@DisplayName("EmailSender")
class EmailSenderTest {

    private ApplicationConfiguration applicationConfiguration;
    private EmailService emailService;
    private EmailSender emailSender;

    @BeforeEach
    void setUp() {
        applicationConfiguration = mock(ApplicationConfiguration.class);
        MailConfig mailConfig = mock(MailConfig.class);
        when(applicationConfiguration.getMailConfig()).thenReturn(mailConfig);
        when(mailConfig.getCopyToEmailAddress()).thenReturn("copyto@example.com");

        emailService = mock(EmailService.class);
        emailSender = new EmailSender(applicationConfiguration, emailService);
    }

    @Nested
    class ConstructorTests {
        @Test
        void shouldThrowWhenApplicationConfigurationNull() {
            assertThatThrownBy(() -> new EmailSender(null, emailService))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("applicationConfiguration must not be null");
        }

        @Test
        void shouldThrowWhenEmailServiceNull() {
            assertThatThrownBy(() -> new EmailSender(applicationConfiguration, null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("emailService must not be null");
        }
    }

    @Nested
    class SendTemplateEmailTests {

        @Test
        void shouldSkipWhenToEmailNull() {
            // call public method with null primary recipient; implementation will still send to copyToEmailAddress
            emailSender.sendUserMigrationEmail("fn","ln","login", null, "link", "expiry", "from", "en");
            // should have called emailService once for the copyTo address
            ArgumentCaptor<List> toCaptor = ArgumentCaptor.forClass(List.class);
            verify(emailService, times(1)).sendTemplateEmail(org.mockito.ArgumentMatchers.anyString(), toCaptor.capture(), org.mockito.ArgumentMatchers.anyMap());
            assertThat(toCaptor.getValue()).containsExactly("copyto@example.com");
        }

        @Test
        void shouldCallEmailServiceForMigration() {
            // Arrange
            final EmailResultCollector<EmailSendResult> collector = mock(EmailResultCollector.class);
            when(collector.getFailedEmailList()).thenReturn(Collections.emptyList());
            when(emailService.sendTemplateEmail(org.mockito.ArgumentMatchers.eq(EmailSender.MIGRATE_USER_EMAIL_TEMPLATE_NAME), org.mockito.ArgumentMatchers.anyList(), org.mockito.ArgumentMatchers.anyMap())).thenReturn(collector);

            // Act
            emailSender.sendUserMigrationEmail("fn","ln","login", "to@example.com", "link", "expiry", "from", "en");

            // Assert
            ArgumentCaptor<String> templateCaptor = ArgumentCaptor.forClass(String.class);
            ArgumentCaptor<List> toCaptor = ArgumentCaptor.forClass(List.class);
            ArgumentCaptor<Map> varsCaptor = ArgumentCaptor.forClass(Map.class);

            verify(emailService, times(2)).sendTemplateEmail(templateCaptor.capture(), toCaptor.capture(), varsCaptor.capture());

            List<String> capturedTemplates = templateCaptor.getAllValues();
            assertThat(capturedTemplates).containsExactly(EmailSender.MIGRATE_USER_EMAIL_TEMPLATE_NAME, EmailSender.MIGRATE_USER_EMAIL_TEMPLATE_NAME);

            List<List> capturedTos = toCaptor.getAllValues();
            assertThat(capturedTos.get(0)).contains("to@example.com");
            assertThat(capturedTos.get(1)).contains("copyto@example.com");

            Map<String, Object> vars = varsCaptor.getValue();
            assertThat(vars.get("firstName")).isEqualTo("fn");
            assertThat(vars.get("loginName")).isEqualTo("login");
            assertThat(vars.get("resetPasswordLink")).isEqualTo("link");
        }

        @Test
        void shouldLogErrorWhenCollectorHasFailedEmail() {
            final EmailResultCollector<EmailSendResult> collector = mock(EmailResultCollector.class);
            EmailSendResult res = mock(EmailSendResult.class);
            when(res.getException()).thenReturn(new RuntimeException("boom"));
            when(collector.getFailedEmailList()).thenReturn(Collections.singletonList(res));
            when(emailService.sendTemplateEmail(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyList(), org.mockito.ArgumentMatchers.anyMap())).thenReturn(collector);

            emailSender.sendUserMigrationEmail("fn","ln","login", "to@example.com", "link", "expiry", "from", "en");

            // verify it still called emailService twice (to and copyto)
            verify(emailService, times(2)).sendTemplateEmail(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyList(), org.mockito.ArgumentMatchers.anyMap());
        }

        @Test
        void shouldHandleEmailServiceThrowing() {
            doThrow(new RuntimeException("service down")).when(emailService).sendTemplateEmail(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyList(), org.mockito.ArgumentMatchers.anyMap());

            // ensure no exception is propagated
            emailSender.sendUserMigrationEmail("fn","ln","login", "to@example.com", "link", "expiry", "from", "en");

            // still attempted to call twice
            verify(emailService, times(2)).sendTemplateEmail(org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.anyList(), org.mockito.ArgumentMatchers.anyMap());
        }
    }
}
