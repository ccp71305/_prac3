package com.inttra.mercury.utils.email;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.api.MailContent;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

/**
 * Email client for sending emails using AWS SES via cloud-sdk-aws.
 * Migrated from AWS SDK 1.x to AWS SDK 2.x.
 *
 */
@Slf4j
public class EmailClient {

    private final String fromAddress;
    private final EmailService emailService;

    @Inject
    public EmailClient(ApplicationConfiguration applicationConfiguration, EmailService emailService) {
        if (applicationConfiguration == null) {
            throw new IllegalArgumentException("applicationConfiguration must not be null");
        }
        if (emailService == null) {
            throw new IllegalArgumentException("emailService must not be null");
        }
        this.fromAddress = applicationConfiguration.getMailConfig().getSenderEmailAddress();
        this.emailService = emailService;
    }

    public void sendClientSetupMail(String to, String message) {
        if (to == null || to.trim().isEmpty()) {
            log.error("Cannot send email: recipient address is null or empty");
            return;
        }
        if (message == null || message.trim().isEmpty()) {
            log.error("Cannot send email: message content is null or empty");
            return;
        }
        
        try {
            final MailContent content = new SimpleMailContent("INTTRA API Setup", message, null);
            emailService.sendEmail(fromAddress, Collections.singletonList(to), content);
            log.info("Client setup email sent successfully to: {}", to);
        } catch (Exception ex) {
            log.error("Failed to send client setup email to: {}", to, ex);
        }
    }

    /**
     * Simple implementation of MailContent for sending HTML emails.
     */
    private static final class SimpleMailContent implements MailContent {
        private final String subject;
        private final String htmlBody;
        private final String textBody;

        public SimpleMailContent(String subject, String htmlBody, String textBody) {
            this.subject = subject;
            this.htmlBody = htmlBody;
            this.textBody = textBody;
        }

        @Override
        public String getSubject() {
            return subject;
        }

        @Override
        public String getHtmlBody() {
            return htmlBody;
        }

        @Override
        public String getTextBody() {
            return textBody;
        }

        @Override
        public List<Attachment> getAttachments() {
            return Collections.emptyList();
        }
    }
}
