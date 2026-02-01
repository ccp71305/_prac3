package com.inttra.mercury.user.service.email;

import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.MailConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("EmailSender Unit Tests")
class EmailSenderUnitTest {

    private ApplicationConfiguration applicationConfiguration;
    private MailConfig mailConfig;
    private EmailService emailService;
    private EmailSender emailSender;

    private static final String COPY_TO_EMAIL = "copyto@example.com";

    @BeforeEach
    void setUp() {
        applicationConfiguration = mock(ApplicationConfiguration.class);
        mailConfig = mock(MailConfig.class);
        emailService = mock(EmailService.class);

        when(applicationConfiguration.getMailConfig()).thenReturn(mailConfig);
        when(mailConfig.getCopyToEmailAddress()).thenReturn(COPY_TO_EMAIL);

        emailSender = new EmailSender(applicationConfiguration, emailService);
    }

    @Test
    @DisplayName("sendResetPwdEmail should send email to user and copyTo address with correct template")
    void testSendResetPwdEmail() {
        // Arrange
        String firstName = "John";
        String lastName = "Doe";
        String loginName = "jdoe";
        String communicationEmail = "jdoe@example.com";
        String resetPasswordLink = "https://example.com/reset?token=abc123";
        String resetPasswordLinkExpiryTime = "24 hours";
        String fromEmail = "noreply@example.com";
        String preferredLanguage = "en";

        // Act
        emailSender.sendResetPwdEmail(firstName, lastName, loginName, communicationEmail, 
            resetPasswordLink, resetPasswordLinkExpiryTime, fromEmail, preferredLanguage);

        // Assert
        ArgumentCaptor<String> templateCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List> toCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<Map> varsCaptor = ArgumentCaptor.forClass(Map.class);

        verify(emailService, times(2)).sendTemplateEmail(templateCaptor.capture(), toCaptor.capture(), varsCaptor.capture());

        List<String> capturedTemplates = templateCaptor.getAllValues();
        assertThat(capturedTemplates).containsExactly(
            EmailSender.RESET_PASSWORD_EMAIL_TEMPLATE_NAME,
            EmailSender.RESET_PASSWORD_EMAIL_TEMPLATE_NAME
        );

        List<List> capturedTos = toCaptor.getAllValues();
        assertThat(capturedTos.get(0)).containsExactly(communicationEmail);
        assertThat(capturedTos.get(1)).containsExactly(COPY_TO_EMAIL);

        List<Map> capturedVars = varsCaptor.getAllValues();
        @SuppressWarnings("unchecked")
        Map<String, Object> vars = (Map<String, Object>) capturedVars.get(0);
        assertThat(vars).containsEntry("firstName", firstName);
        assertThat(vars).containsEntry("lastName", lastName);
        assertThat(vars).containsEntry("loginName", loginName);
        assertThat(vars).containsEntry("communicationEmail", communicationEmail);
        assertThat(vars).containsEntry("resetPasswordLink", resetPasswordLink);
        assertThat(vars).containsEntry("resetPasswordLinkExpiryTime", resetPasswordLinkExpiryTime);
        assertThat(vars).containsEntry("fromEmail", fromEmail);
        assertThat(vars).containsEntry("preferredLanguage", preferredLanguage);
    }

    @Test
    @DisplayName("sendResetPwdEmail should send email with null values")
    void testSendResetPwdEmailWithNullValues() {
        // Act
        emailSender.sendResetPwdEmail(null, null, null, null, null, null, null, null);

        // Assert
        verify(emailService, times(2)).sendTemplateEmail(
            eq(EmailSender.RESET_PASSWORD_EMAIL_TEMPLATE_NAME),
            anyList(),
            anyMap()
        );
    }

    @Test
    @DisplayName("sendUserActivationEmail should send email to user and copyTo address with correct template")
    void testSendUserActivationEmail() {
        // Arrange
        String firstName = "Jane";
        String lastName = "Smith";
        String loginName = "jsmith";
        String communicationEmail = "jsmith@example.com";
        String resetPasswordLink = "https://example.com/activate?token=xyz789";
        String resetPasswordLinkExpiryTime = "48 hours";
        String fromEmail = "admin@example.com";
        String preferredLanguage = "es";

        // Act
        emailSender.sendUserActivationEmail(firstName, lastName, loginName, communicationEmail,
            resetPasswordLink, resetPasswordLinkExpiryTime, fromEmail, preferredLanguage);

        // Assert
        ArgumentCaptor<String> templateCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List> toCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<Map> varsCaptor = ArgumentCaptor.forClass(Map.class);

        verify(emailService, times(2)).sendTemplateEmail(templateCaptor.capture(), toCaptor.capture(), varsCaptor.capture());

        List<String> capturedTemplates = templateCaptor.getAllValues();
        assertThat(capturedTemplates).containsExactly(
            EmailSender.ACTIVATE_USER_EMAIL_TEMPLATE_NAME,
            EmailSender.ACTIVATE_USER_EMAIL_TEMPLATE_NAME
        );

        List<List> capturedTos = toCaptor.getAllValues();
        assertThat(capturedTos.get(0)).containsExactly(communicationEmail);
        assertThat(capturedTos.get(1)).containsExactly(COPY_TO_EMAIL);

        List<Map> capturedVars = varsCaptor.getAllValues();
        @SuppressWarnings("unchecked")
        Map<String, Object> vars = (Map<String, Object>) capturedVars.get(0);
        assertThat(vars).containsEntry("firstName", firstName);
        assertThat(vars).containsEntry("lastName", lastName);
        assertThat(vars).containsEntry("loginName", loginName);
        assertThat(vars).containsEntry("communicationEmail", communicationEmail);
        assertThat(vars).containsEntry("resetPasswordLink", resetPasswordLink);
        assertThat(vars).containsEntry("resetPasswordLinkExpiryTime", resetPasswordLinkExpiryTime);
        assertThat(vars).containsEntry("fromEmail", fromEmail);
        assertThat(vars).containsEntry("preferredLanguage", preferredLanguage);
    }

    @Test
    @DisplayName("sendUserActivationEmail should send email with empty strings")
    void testSendUserActivationEmailWithEmptyStrings() {
        // Act
        emailSender.sendUserActivationEmail("", "", "", "", "", "", "", "");

        // Assert
        verify(emailService, times(2)).sendTemplateEmail(
            eq(EmailSender.ACTIVATE_USER_EMAIL_TEMPLATE_NAME),
            anyList(),
            anyMap()
        );
    }

    @Test
    @DisplayName("sendChangePwdConfirmationEmail should send email to user and copyTo address with correct template")
    void testSendChangePwdConfirmationEmail() {
        // Arrange
        String firstName = "Bob";
        String lastName = "Johnson";
        String loginName = "bjohnson";
        String communicationEmail = "bjohnson@example.com";
        String fromEmail = "support@example.com";
        String preferredLanguage = "fr";

        // Act
        emailSender.sendChangePwdConfirmationEmail(firstName, lastName, loginName, communicationEmail, fromEmail, preferredLanguage);

        // Assert
        ArgumentCaptor<String> templateCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List> toCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<Map> varsCaptor = ArgumentCaptor.forClass(Map.class);

        verify(emailService, times(2)).sendTemplateEmail(templateCaptor.capture(), toCaptor.capture(), varsCaptor.capture());

        List<String> capturedTemplates = templateCaptor.getAllValues();
        assertThat(capturedTemplates).containsExactly(
            EmailSender.CHANGE_PASSWORD_CONF_EMAIL_TEMPLATE_NAME,
            EmailSender.CHANGE_PASSWORD_CONF_EMAIL_TEMPLATE_NAME
        );

        List<List> capturedTos = toCaptor.getAllValues();
        assertThat(capturedTos.get(0)).containsExactly(communicationEmail);
        assertThat(capturedTos.get(1)).containsExactly(COPY_TO_EMAIL);

        List<Map> capturedVars = varsCaptor.getAllValues();
        @SuppressWarnings("unchecked")
        Map<String, Object> vars = (Map<String, Object>) capturedVars.get(0);
        assertThat(vars).containsEntry("firstName", firstName);
        assertThat(vars).containsEntry("lastName", lastName);
        assertThat(vars).containsEntry("loginName", loginName);
        assertThat(vars).containsEntry("communicationEmail", communicationEmail);
        assertThat(vars).containsEntry("fromEmail", fromEmail);
        assertThat(vars).containsEntry("preferredLanguage", preferredLanguage);
        assertThat(vars).doesNotContainKey("resetPasswordLink");
        assertThat(vars).doesNotContainKey("resetPasswordLinkExpiryTime");
    }

    @Test
    @DisplayName("sendChangePwdConfirmationEmail should handle null parameters")
    void testSendChangePwdConfirmationEmailWithNulls() {
        // Act
        emailSender.sendChangePwdConfirmationEmail(null, null, null, null, null, null);

        // Assert
        verify(emailService, times(2)).sendTemplateEmail(
            eq(EmailSender.CHANGE_PASSWORD_CONF_EMAIL_TEMPLATE_NAME),
            anyList(),
            anyMap()
        );
    }

    @Test
    @DisplayName("sendMigrationConfirmationEmail should send email to user and copyTo address with correct template")
    void testSendMigrationConfirmationEmail() {
        // Arrange
        String firstName = "Alice";
        String lastName = "Williams";
        String loginName = "awilliams";
        String communicationEmail = "awilliams@example.com";
        String fromEmail = "migration@example.com";
        String preferredLanguage = "de";

        // Act
        emailSender.sendMigrationConfirmationEmail(firstName, lastName, loginName, communicationEmail, fromEmail, preferredLanguage);

        // Assert
        ArgumentCaptor<String> templateCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List> toCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<Map> varsCaptor = ArgumentCaptor.forClass(Map.class);

        verify(emailService, times(2)).sendTemplateEmail(templateCaptor.capture(), toCaptor.capture(), varsCaptor.capture());

        List<String> capturedTemplates = templateCaptor.getAllValues();
        assertThat(capturedTemplates).containsExactly(
            EmailSender.MIGRATION_CONF_EMAIL_TEMPLATE_NAME,
            EmailSender.MIGRATION_CONF_EMAIL_TEMPLATE_NAME
        );

        List<List> capturedTos = toCaptor.getAllValues();
        assertThat(capturedTos.get(0)).containsExactly(communicationEmail);
        assertThat(capturedTos.get(1)).containsExactly(COPY_TO_EMAIL);

        List<Map> capturedVars = varsCaptor.getAllValues();
        @SuppressWarnings("unchecked")
        Map<String, Object> vars = (Map<String, Object>) capturedVars.get(0);
        assertThat(vars).containsEntry("firstName", firstName);
        assertThat(vars).containsEntry("lastName", lastName);
        assertThat(vars).containsEntry("loginName", loginName);
        assertThat(vars).containsEntry("communicationEmail", communicationEmail);
        assertThat(vars).containsEntry("fromEmail", fromEmail);
        assertThat(vars).containsEntry("preferredLanguage", preferredLanguage);
        assertThat(vars).doesNotContainKey("activateLink");
        assertThat(vars).doesNotContainKey("activateLinkExpiryTime");
    }

    @Test
    @DisplayName("sendMigrationConfirmationEmail should send with mixed null and valid values")
    void testSendMigrationConfirmationEmailWithMixedValues() {
        // Act
        emailSender.sendMigrationConfirmationEmail("Test", null, "testuser", "test@example.com", null, "en");

        // Assert
        ArgumentCaptor<Map> varsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(emailService, times(2)).sendTemplateEmail(anyString(), anyList(), varsCaptor.capture());

        List<Map> capturedVars = varsCaptor.getAllValues();
        @SuppressWarnings("unchecked")
        Map<String, Object> vars = (Map<String, Object>) capturedVars.get(0);
        assertThat(vars).containsEntry("firstName", "Test");
        assertThat(vars).containsEntry("lastName", null);
    }

    @Test
    @DisplayName("sendUserMigrationEmail should send email to user and copyTo address with correct template")
    void testSendUserMigrationEmail() {
        // Arrange
        String firstName = "Charlie";
        String lastName = "Brown";
        String loginName = "cbrown";
        String communicationEmail = "cbrown@example.com";
        String activateLink = "https://example.com/migrate?token=mig456";
        String activateLinkExpiryTime = "72 hours";
        String fromEmail = "migration@example.com";
        String preferredLanguage = "it";

        // Act
        emailSender.sendUserMigrationEmail(firstName, lastName, loginName, communicationEmail,
            activateLink, activateLinkExpiryTime, fromEmail, preferredLanguage);

        // Assert
        ArgumentCaptor<String> templateCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List> toCaptor = ArgumentCaptor.forClass(List.class);
        ArgumentCaptor<Map> varsCaptor = ArgumentCaptor.forClass(Map.class);

        verify(emailService, times(2)).sendTemplateEmail(templateCaptor.capture(), toCaptor.capture(), varsCaptor.capture());

        List<String> capturedTemplates = templateCaptor.getAllValues();
        assertThat(capturedTemplates).containsExactly(
            EmailSender.MIGRATE_USER_EMAIL_TEMPLATE_NAME,
            EmailSender.MIGRATE_USER_EMAIL_TEMPLATE_NAME
        );

        List<List> capturedTos = toCaptor.getAllValues();
        assertThat(capturedTos.get(0)).containsExactly(communicationEmail);
        assertThat(capturedTos.get(1)).containsExactly(COPY_TO_EMAIL);

        List<Map> capturedVars = varsCaptor.getAllValues();
        @SuppressWarnings("unchecked")
        Map<String, Object> vars = (Map<String, Object>) capturedVars.get(0);
        assertThat(vars).containsEntry("firstName", firstName);
        assertThat(vars).containsEntry("lastName", lastName);
        assertThat(vars).containsEntry("loginName", loginName);
        assertThat(vars).containsEntry("communicationEmail", communicationEmail);
        assertThat(vars).containsEntry("activateLink", activateLink);
        assertThat(vars).containsEntry("activateLinkExpiryTime", activateLinkExpiryTime);
        assertThat(vars).containsEntry("fromEmail", fromEmail);
        assertThat(vars).containsEntry("preferredLanguage", preferredLanguage);
    }

    @Test
    @DisplayName("sendUserMigrationEmail should handle all null parameters")
    void testSendUserMigrationEmailWithAllNulls() {
        // Act
        emailSender.sendUserMigrationEmail(null, null, null, null, null, null, null, null);

        // Assert
        ArgumentCaptor<Map> varsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(emailService, times(2)).sendTemplateEmail(
            eq(EmailSender.MIGRATE_USER_EMAIL_TEMPLATE_NAME),
            anyList(),
            varsCaptor.capture()
        );

        List<Map> capturedVars = varsCaptor.getAllValues();
        @SuppressWarnings("unchecked")
        Map<String, Object> vars = (Map<String, Object>) capturedVars.get(0);
        assertThat(vars).hasSize(8);
        assertThat(vars.values()).containsOnly((Object) null);
    }

    @Test
    @DisplayName("sendUserMigrationEmail should send with special characters in parameters")
    void testSendUserMigrationEmailWithSpecialCharacters() {
        // Act
        emailSender.sendUserMigrationEmail(
            "John<>",
            "O'Brien",
            "user&login",
            "test+email@example.com",
            "https://example.com/link?param=value&other=123",
            "24/7 available",
            "no-reply@example.com",
            "en-US"
        );

        // Assert
        ArgumentCaptor<Map> varsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(emailService, times(2)).sendTemplateEmail(anyString(), anyList(), varsCaptor.capture());

        List<Map> capturedVars = varsCaptor.getAllValues();
        @SuppressWarnings("unchecked")
        Map<String, Object> vars = (Map<String, Object>) capturedVars.get(0);
        assertThat(vars).containsEntry("firstName", "John<>");
        assertThat(vars).containsEntry("lastName", "O'Brien");
        assertThat(vars).containsEntry("loginName", "user&login");
    }

    @Test
    @DisplayName("all methods should use the correct template constants")
    void testTemplateConstants() {
        // Assert that constants are defined correctly
        assertThat(EmailSender.RESET_PASSWORD_EMAIL_TEMPLATE_NAME).isEqualTo("ResetPasswordEmailTemplate");
        assertThat(EmailSender.CHANGE_PASSWORD_CONF_EMAIL_TEMPLATE_NAME).isEqualTo("ChangePasswordConfirmationEmailTemplate");
        assertThat(EmailSender.MIGRATION_CONF_EMAIL_TEMPLATE_NAME).isEqualTo("MigrationConfirmationEmailTemplate");
        assertThat(EmailSender.ACTIVATE_USER_EMAIL_TEMPLATE_NAME).isEqualTo("ActivateUserEmailTemplate");
        assertThat(EmailSender.MIGRATE_USER_EMAIL_TEMPLATE_NAME).isEqualTo("MigrateUserEmailTemplate");
    }

    @Test
    @DisplayName("sendPasswordEmail private method should be tested via sendResetPwdEmail - verify all parameters passed correctly")
    void testSendPasswordEmailThroughResetPwd() {
        // Arrange
        String firstName = "Test";
        String lastName = "User";
        String loginName = "tuser";
        String communicationEmail = "tuser@example.com";
        String resetPasswordLink = "https://link.com";
        String resetPasswordLinkExpiryTime = "1 hour";
        String fromEmail = "from@example.com";
        String preferredLanguage = "pt";

        // Act
        emailSender.sendResetPwdEmail(firstName, lastName, loginName, communicationEmail,
            resetPasswordLink, resetPasswordLinkExpiryTime, fromEmail, preferredLanguage);

        // Assert - verify private method sendPasswordEmail was called correctly
        ArgumentCaptor<Map> varsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(emailService, times(2)).sendTemplateEmail(anyString(), anyList(), varsCaptor.capture());

        List<Map> allVars = varsCaptor.getAllValues();
        
        // First call to user email
        @SuppressWarnings("unchecked")
        Map<String, Object> userVars = (Map<String, Object>) allVars.get(0);
        assertThat(userVars).containsKeys("firstName", "lastName", "loginName", "communicationEmail",
            "resetPasswordLink", "resetPasswordLinkExpiryTime", "fromEmail", "preferredLanguage");
        assertThat(userVars.get("communicationEmail")).isEqualTo(communicationEmail);

        // Second call to copyTo email
        @SuppressWarnings("unchecked")
        Map<String, Object> copyToVars = (Map<String, Object>) allVars.get(1);
        assertThat(copyToVars).containsKeys("firstName", "lastName", "loginName", "communicationEmail",
            "resetPasswordLink", "resetPasswordLinkExpiryTime", "fromEmail", "preferredLanguage");
        assertThat(copyToVars.get("communicationEmail")).isEqualTo(COPY_TO_EMAIL);
    }

    @Test
    @DisplayName("sendPasswordEmail private method should be tested via sendUserActivationEmail - verify different template")
    void testSendPasswordEmailThroughActivation() {
        // Act
        emailSender.sendUserActivationEmail("A", "B", "C", "d@e.com", "link", "time", "from", "lang");

        // Assert - verify private method was called with activation template
        ArgumentCaptor<String> templateCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService, times(2)).sendTemplateEmail(templateCaptor.capture(), anyList(), anyMap());

        List<String> templates = templateCaptor.getAllValues();
        assertThat(templates).allMatch(t -> t.equals(EmailSender.ACTIVATE_USER_EMAIL_TEMPLATE_NAME));
    }

    @Test
    @DisplayName("sendConfirmationEmail private method should be tested via sendChangePwdConfirmationEmail - verify parameters")
    void testSendConfirmationEmailThroughChangePwd() {
        // Arrange
        String firstName = "Conf";
        String lastName = "Test";
        String loginName = "ctest";
        String communicationEmail = "ctest@example.com";
        String fromEmail = "sender@example.com";
        String preferredLanguage = "ja";

        // Act
        emailSender.sendChangePwdConfirmationEmail(firstName, lastName, loginName, 
            communicationEmail, fromEmail, preferredLanguage);

        // Assert - verify private method sendConfirmationEmail was called correctly
        ArgumentCaptor<Map> varsCaptor = ArgumentCaptor.forClass(Map.class);
        verify(emailService, times(2)).sendTemplateEmail(anyString(), anyList(), varsCaptor.capture());

        List<Map> allVars = varsCaptor.getAllValues();
        
        @SuppressWarnings("unchecked")
        Map<String, Object> vars = (Map<String, Object>) allVars.get(0);
        assertThat(vars).containsKeys("firstName", "lastName", "loginName", "communicationEmail", 
            "fromEmail", "preferredLanguage");
        assertThat(vars).doesNotContainKeys("resetPasswordLink", "resetPasswordLinkExpiryTime", 
            "activateLink", "activateLinkExpiryTime");
        assertThat(vars).hasSize(6);
    }

    @Test
    @DisplayName("sendConfirmationEmail private method should be tested via sendMigrationConfirmationEmail - verify different template")
    void testSendConfirmationEmailThroughMigrationConf() {
        // Act
        emailSender.sendMigrationConfirmationEmail("X", "Y", "Z", "xyz@e.com", "from", "lang");

        // Assert - verify private method was called with migration confirmation template
        ArgumentCaptor<String> templateCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<List> toCaptor = ArgumentCaptor.forClass(List.class);
        
        verify(emailService, times(2)).sendTemplateEmail(templateCaptor.capture(), toCaptor.capture(), anyMap());

        List<String> templates = templateCaptor.getAllValues();
        assertThat(templates).allMatch(t -> t.equals(EmailSender.MIGRATION_CONF_EMAIL_TEMPLATE_NAME));

        List<List> recipients = toCaptor.getAllValues();
        assertThat(recipients.get(0)).containsExactly("xyz@e.com");
        assertThat(recipients.get(1)).containsExactly(COPY_TO_EMAIL);
    }

    @Test
    @DisplayName("copyToEmailAddress should be retrieved from ApplicationConfiguration during construction")
    void testCopyToEmailAddressInitialization() {
        // Arrange
        ApplicationConfiguration newConfig = mock(ApplicationConfiguration.class);
        MailConfig newMailConfig = mock(MailConfig.class);
        when(newConfig.getMailConfig()).thenReturn(newMailConfig);
        when(newMailConfig.getCopyToEmailAddress()).thenReturn("different@example.com");

        // Act
        EmailSender newSender = new EmailSender(newConfig, emailService);
        newSender.sendChangePwdConfirmationEmail("F", "L", "login", "user@e.com", "from", "en");

        // Assert
        ArgumentCaptor<List> toCaptor = ArgumentCaptor.forClass(List.class);
        verify(emailService, times(2)).sendTemplateEmail(anyString(), toCaptor.capture(), anyMap());

        List<List> recipients = toCaptor.getAllValues();
        assertThat(recipients.get(1)).containsExactly("different@example.com");
    }

    @Test
    @DisplayName("emailService should be called exactly twice for each public method - sendResetPwdEmail")
    void testEmailServiceCalledTwiceForResetPwd() {
        emailSender.sendResetPwdEmail("f", "l", "u", "e@e.com", "link", "time", "from", "lang");
        verify(emailService, times(2)).sendTemplateEmail(anyString(), anyList(), anyMap());
    }

    @Test
    @DisplayName("emailService should be called exactly twice for each public method - sendUserActivationEmail")
    void testEmailServiceCalledTwiceForActivation() {
        emailSender.sendUserActivationEmail("f", "l", "u", "e@e.com", "link", "time", "from", "lang");
        verify(emailService, times(2)).sendTemplateEmail(anyString(), anyList(), anyMap());
    }

    @Test
    @DisplayName("emailService should be called exactly twice for each public method - sendChangePwdConfirmationEmail")
    void testEmailServiceCalledTwiceForChangePwdConf() {
        emailSender.sendChangePwdConfirmationEmail("f", "l", "u", "e@e.com", "from", "lang");
        verify(emailService, times(2)).sendTemplateEmail(anyString(), anyList(), anyMap());
    }

    @Test
    @DisplayName("emailService should be called exactly twice for each public method - sendMigrationConfirmationEmail")
    void testEmailServiceCalledTwiceForMigrationConf() {
        emailSender.sendMigrationConfirmationEmail("f", "l", "u", "e@e.com", "from", "lang");
        verify(emailService, times(2)).sendTemplateEmail(anyString(), anyList(), anyMap());
    }

    @Test
    @DisplayName("emailService should be called exactly twice for each public method - sendUserMigrationEmail")
    void testEmailServiceCalledTwiceForUserMigration() {
        emailSender.sendUserMigrationEmail("f", "l", "u", "e@e.com", "link", "time", "from", "lang");
        verify(emailService, times(2)).sendTemplateEmail(anyString(), anyList(), anyMap());
    }
}
