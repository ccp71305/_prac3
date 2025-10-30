package com.inttra.mercury.utils.email;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.legacy.api.EmailResultCollector;
import com.inttra.mercury.cloudsdk.email.model.EmailSendResult;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Email sender service for sending templated emails using AWS SES via cloud-sdk-aws.
 * Migrated from AWS SDK 1.x HandlebarsTemplateEmailSender to AWS SDK 2.x EmailService.

 */
@Slf4j
public class EmailSender {

    public static final String RESET_PASSWORD_EMAIL_TEMPLATE_NAME = "ResetPasswordEmailTemplate";
    public static final String CHANGE_PASSWORD_CONF_EMAIL_TEMPLATE_NAME = "ChangePasswordConfirmationEmailTemplate";
    public static final String MIGRATION_CONF_EMAIL_TEMPLATE_NAME = "MigrationConfirmationEmailTemplate";
    public static final String ACTIVATE_USER_EMAIL_TEMPLATE_NAME = "ActivateUserEmailTemplate";
    public static final String MIGRATE_USER_EMAIL_TEMPLATE_NAME = "MigrateUserEmailTemplate";
    
    private final EmailService emailService;
    private final String copyToEmailAddress;

    @Inject
    public EmailSender(ApplicationConfiguration applicationConfiguration, EmailService emailService) {
        if (applicationConfiguration == null) {
            throw new IllegalArgumentException("applicationConfiguration must not be null");
        }
        if (emailService == null) {
            throw new IllegalArgumentException("emailService must not be null");
        }
        this.emailService = emailService;
        this.copyToEmailAddress = applicationConfiguration.getMailConfig().getCopyToEmailAddress();
    }

    public void sendResetPwdEmail(String firstName, String lastName, String loginName, String communicationEmail, 
                                  String resetPasswordLink, String resetPasswordLinkExpiryTime, String fromEmail, 
                                  String preferredLanguage) {
        sendPasswordEmail(firstName, lastName, loginName, communicationEmail, resetPasswordLink, 
                         resetPasswordLinkExpiryTime, fromEmail, RESET_PASSWORD_EMAIL_TEMPLATE_NAME, preferredLanguage);
        sendPasswordEmail(firstName, lastName, loginName, copyToEmailAddress, resetPasswordLink, 
                         resetPasswordLinkExpiryTime, fromEmail, RESET_PASSWORD_EMAIL_TEMPLATE_NAME, preferredLanguage);
    }

    public void sendUserActivationEmail(String firstName, String lastName, String loginName, String communicationEmail, 
                                       String resetPasswordLink, String resetPasswordLinkExpiryTime, String fromEmail, 
                                       String preferredLanguage) {
        sendPasswordEmail(firstName, lastName, loginName, communicationEmail, resetPasswordLink, 
                         resetPasswordLinkExpiryTime, fromEmail, ACTIVATE_USER_EMAIL_TEMPLATE_NAME, preferredLanguage);
        sendPasswordEmail(firstName, lastName, loginName, copyToEmailAddress, resetPasswordLink, 
                         resetPasswordLinkExpiryTime, fromEmail, ACTIVATE_USER_EMAIL_TEMPLATE_NAME, preferredLanguage);
    }

    public void sendChangePwdConfirmationEmail(String firstName, String lastName, String loginName, 
                                              String communicationEmail, String fromEmail, String preferredLanguage) {
        sendConfirmationEmail(firstName, lastName, loginName, communicationEmail, fromEmail, 
                            CHANGE_PASSWORD_CONF_EMAIL_TEMPLATE_NAME, preferredLanguage);
        sendConfirmationEmail(firstName, lastName, loginName, copyToEmailAddress, fromEmail, 
                            CHANGE_PASSWORD_CONF_EMAIL_TEMPLATE_NAME, preferredLanguage);
    }

    public void sendMigrationConfirmationEmail(String firstName, String lastName, String loginName, 
                                              String communicationEmail, String fromEmail, String preferredLanguage) {
        sendConfirmationEmail(firstName, lastName, loginName, communicationEmail, fromEmail, 
                            MIGRATION_CONF_EMAIL_TEMPLATE_NAME, preferredLanguage);
        sendConfirmationEmail(firstName, lastName, loginName, copyToEmailAddress, fromEmail, 
                            MIGRATION_CONF_EMAIL_TEMPLATE_NAME, preferredLanguage);
    }

    public void sendUserMigrationEmail(String firstName, String lastName, String loginName, String communicationEmail, 
                                      String activateLink, String activateLinkExpiryTime, String fromEmail, 
                                      String preferredLanguage) {
        final Map<String, Object> vars = buildEmailVariables(firstName, lastName, loginName, communicationEmail, 
                                                             activateLink, activateLinkExpiryTime, fromEmail, 
                                                             preferredLanguage);

        sendTemplateEmail(MIGRATE_USER_EMAIL_TEMPLATE_NAME, communicationEmail, vars);
        sendTemplateEmail(MIGRATE_USER_EMAIL_TEMPLATE_NAME, copyToEmailAddress, vars);
    }

    private void sendConfirmationEmail(String firstName, String lastName, String loginName, String communicationEmail, 
                                      String fromEmail, String emailTemplateName, String preferredLanguage) {
        final Map<String, Object> vars = new HashMap<>();
        vars.put("firstName", firstName);
        vars.put("lastName", lastName);
        vars.put("loginName", loginName);
        vars.put("communicationEmail", communicationEmail);
        vars.put("fromEmail", fromEmail);
        vars.put("preferredLanguage", preferredLanguage);

        sendTemplateEmail(emailTemplateName, communicationEmail, vars);
    }

    private void sendPasswordEmail(String firstName, String lastName, String loginName, String communicationEmail, 
                                  String resetPasswordLink, String resetPasswordLinkExpiryTime, String fromEmail, 
                                  String templateToUse, String preferredLanguage) {
        final Map<String, Object> vars = buildEmailVariables(firstName, lastName, loginName, communicationEmail, 
                                                             resetPasswordLink, resetPasswordLinkExpiryTime, fromEmail, 
                                                             preferredLanguage);

        sendTemplateEmail(templateToUse, communicationEmail, vars);
    }

    private Map<String, Object> buildEmailVariables(String firstName, String lastName, String loginName, 
                                                    String communicationEmail, String linkOrActivateLink, 
                                                    String linkExpiryTime, String fromEmail, String preferredLanguage) {
        final Map<String, Object> vars = new HashMap<>();
        vars.put("firstName", firstName);
        vars.put("lastName", lastName);
        vars.put("loginName", loginName);
        vars.put("communicationEmail", communicationEmail);
        vars.put("fromEmail", fromEmail);
        vars.put("preferredLanguage", preferredLanguage);
        
        // Handle both resetPasswordLink and activateLink
        vars.put("resetPasswordLink", linkOrActivateLink);
        vars.put("activateLink", linkOrActivateLink);
        
        // Handle both resetPasswordLinkExpiryTime and activateLinkExpiryTime
        vars.put("resetPasswordLinkExpiryTime", linkExpiryTime);
        vars.put("activateLinkExpiryTime", linkExpiryTime);
        
        return vars;
    }

    private void sendTemplateEmail(String templateName, String toEmail, Map<String, Object> vars) {
        if (toEmail == null || toEmail.trim().isEmpty()) {
            log.warn("Skipping email send: recipient address is null or empty for template: {}", templateName);
            return;
        }
        
        try {
            final EmailResultCollector<EmailSendResult> resultCollector = emailService.sendTemplateEmail(
                    templateName,
                    Collections.singletonList(toEmail),
                    vars
            );
            
            if (resultCollector != null && resultCollector.getFailedEmailList() != null 
                && !resultCollector.getFailedEmailList().isEmpty()) {
                log.error("Failed to send template email '{}' to {}: {}", 
                         templateName, toEmail, resultCollector.getFailedEmailList().get(0).getException().getMessage());
            } else {
                log.info("Template email '{}' sent successfully to: {}", templateName, toEmail);
            }
        } catch (Exception ex) {
            log.error("Exception sending template email '{}' to {}", templateName, toEmail, ex);
        }
    }
}
