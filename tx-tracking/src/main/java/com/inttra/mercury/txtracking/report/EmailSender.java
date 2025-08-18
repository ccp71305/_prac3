package com.inttra.mercury.txtracking.report;

import com.inttra.mercury.cloudsdk.email.api.EmailService;
import com.inttra.mercury.cloudsdk.email.api.MailContent;
import com.inttra.mercury.cloudsdk.email.impl.MailContentImpl;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

@Slf4j
public class EmailSender {
    private final EmailService emailService;

    @Inject
    public EmailSender(EmailService emailService) {
        this.emailService = emailService;
    }

    public boolean sendReport(String from, String to, String subject, String content) {
        try {
            MailContent mailContent = MailContentImpl.builder()
                .subject(subject)
                .htmlBody(content)
                .build();
            emailService.sendEmail(from, Collections.singletonList(to), mailContent);
            log.debug("Successfully Sent Email to {} with Subject {}", to, subject);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Could not send email", e);
        }
    }

    public boolean sendReportWithCsv(String from, String to, String subject, String content, byte[] csvBytes) {
        try {
            MailContent mailContent = MailContentImpl.builder()
                .subject(subject)
                .htmlBody(content)
                .attachments(List.of(
                    MailContentImpl.AttachmentImpl.builder()
                        .filename("report.csv")
                        .content(csvBytes)
                        .contentType("text/csv")
                        .build()
                ))
                .build();
            emailService.sendEmail(from, Collections.singletonList(to), mailContent);
            log.debug("Successfully Sent Email to {} with Subject {} and CSV attachment", to, subject);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Could not send email with CSV attachment", e);
        }
    }
}
