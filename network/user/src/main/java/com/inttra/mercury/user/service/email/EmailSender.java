package com.inttra.mercury.user.service.email;

import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.email.service.HandlebarsTemplateEmailSender;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class EmailSender {
    public static final String RESET_PASSWORD_EMAIL_TEMPLATE_NAME = "ResetPasswordEmailTemplate";
    public static final String CHANGE_PASSWORD_CONF_EMAIL_TEMPLATE_NAME = "ChangePasswordConfirmationEmailTemplate";
    public static final String MIGRATION_CONF_EMAIL_TEMPLATE_NAME = "MigrationConfirmationEmailTemplate";
    public static final String ACTIVATE_USER_EMAIL_TEMPLATE_NAME = "ActivateUserEmailTemplate";
    public static final String MIGRATE_USER_EMAIL_TEMPLATE_NAME = "MigrateUserEmailTemplate";
    private final HandlebarsTemplateEmailSender emailSender;
    private final String copyToEmailAddress;

    @Inject
    public EmailSender(ApplicationConfiguration applicationConfiguration, HandlebarsTemplateEmailSender handlebarsTemplateEmailSender) {
        this.emailSender = handlebarsTemplateEmailSender;
        this.copyToEmailAddress = applicationConfiguration.getMailConfig().getCopyToEmailAddress();
    }

    public void sendResetPwdEmail(String firstName, String lastName, String loginName, String communicationEmail, String resetPasswordLink, String resetPasswordLinkExpiryTime, String fromEmail, String preferredLanguage) {
        sendPasswordEmail(firstName, lastName, loginName, communicationEmail, resetPasswordLink, resetPasswordLinkExpiryTime, fromEmail, RESET_PASSWORD_EMAIL_TEMPLATE_NAME, preferredLanguage);
        sendPasswordEmail(firstName, lastName, loginName, copyToEmailAddress, resetPasswordLink, resetPasswordLinkExpiryTime, fromEmail, RESET_PASSWORD_EMAIL_TEMPLATE_NAME, preferredLanguage);
        //TODO: Handle Message Send Failure
    }

    public void sendUserActivationEmail(String firstName, String lastName, String loginName, String communicationEmail, String resetPasswordLink, String resetPasswordLinkExpiryTime, String fromEmail, String preferredLanguage) {
        sendPasswordEmail(firstName, lastName, loginName, communicationEmail, resetPasswordLink, resetPasswordLinkExpiryTime, fromEmail, ACTIVATE_USER_EMAIL_TEMPLATE_NAME, preferredLanguage);
        sendPasswordEmail(firstName, lastName, loginName, copyToEmailAddress, resetPasswordLink, resetPasswordLinkExpiryTime, fromEmail, ACTIVATE_USER_EMAIL_TEMPLATE_NAME, preferredLanguage);
    }

    public void sendChangePwdConfirmationEmail(String firstName, String lastName, String loginName, String communicationEmail, String fromEmail, String preferredLanguage) {
        sendConfirmationEmail(firstName, lastName, loginName, communicationEmail, fromEmail, CHANGE_PASSWORD_CONF_EMAIL_TEMPLATE_NAME, preferredLanguage);
        sendConfirmationEmail(firstName, lastName, loginName, copyToEmailAddress, fromEmail, CHANGE_PASSWORD_CONF_EMAIL_TEMPLATE_NAME, preferredLanguage);
        //TODO: Handle Message Send Failure
    }

    public void sendMigrationConfirmationEmail(String firstName, String lastName, String loginName, String communicationEmail, String fromEmail, String preferredLanguage) {
        sendConfirmationEmail(firstName, lastName, loginName, communicationEmail, fromEmail, MIGRATION_CONF_EMAIL_TEMPLATE_NAME, preferredLanguage);
        sendConfirmationEmail(firstName, lastName, loginName, copyToEmailAddress, fromEmail, MIGRATION_CONF_EMAIL_TEMPLATE_NAME, preferredLanguage);
        //TODO: Handle Message Send Failure
    }

    public void sendUserMigrationEmail(String firstName, String lastName, String loginName, String communicationEmail, String activateLink, String activateLinkExpiryTime, String fromEmail, String preferredLanguage) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("firstName", firstName);
        vars.put("lastName", lastName);
        vars.put("loginName", loginName);
        vars.put("communicationEmail", communicationEmail);
        vars.put("activateLink", activateLink);
        vars.put("activateLinkExpiryTime", activateLinkExpiryTime);
        vars.put("fromEmail", fromEmail);
        vars.put("preferredLanguage", preferredLanguage);

        emailSender.sendTemplateEmail(MIGRATE_USER_EMAIL_TEMPLATE_NAME, communicationEmail, firstName + " " + lastName, vars);
        emailSender.sendTemplateEmail(MIGRATE_USER_EMAIL_TEMPLATE_NAME, copyToEmailAddress, firstName + " " + lastName, vars);
    }

    private void sendConfirmationEmail(String firstName, String lastName, String loginName, String communicationEmail, String fromEmail, String emailTemplateName, String preferredLanguage) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("firstName", firstName);
        vars.put("lastName", lastName);
        vars.put("loginName", loginName);
        vars.put("communicationEmail", communicationEmail);
        vars.put("fromEmail", fromEmail);
        vars.put("preferredLanguage", preferredLanguage);

        emailSender.sendTemplateEmail(emailTemplateName, communicationEmail, firstName + " " + lastName, vars);
    }

    private void sendPasswordEmail(String firstName, String lastName, String loginName, String communicationEmail, String resetPasswordLink, String resetPasswordLinkExpiryTime, String fromEmail, String templateToUse, String preferredLanguage) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("firstName", firstName);
        vars.put("lastName", lastName);
        vars.put("loginName", loginName);
        vars.put("communicationEmail", communicationEmail);
        vars.put("resetPasswordLink", resetPasswordLink);
        vars.put("resetPasswordLinkExpiryTime", resetPasswordLinkExpiryTime);
        vars.put("fromEmail", fromEmail);
        vars.put("preferredLanguage", preferredLanguage);

        emailSender.sendTemplateEmail(templateToUse, communicationEmail, firstName + " " + lastName, vars);
    }
}
