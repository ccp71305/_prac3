package com.inttra.mercury.email.service;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.model.RawMessage;
import com.amazonaws.services.simpleemail.model.SendRawEmailRequest;
import com.amazonaws.services.simpleemail.model.SendRawEmailResult;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.email.model.EmailContent;
import com.inttra.mercury.email.model.EmailSendResult;
import lombok.extern.slf4j.Slf4j;

import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Properties;

@Slf4j
@Singleton
public class RawEmailSender {

    private final AmazonSimpleEmailService amazonSimpleEmailService;

    @Inject
    public RawEmailSender(AmazonSimpleEmailService amazonSimpleEmailService) {
        this.amazonSimpleEmailService = amazonSimpleEmailService;
    }

    public EmailSendResult sendEmail(EmailContent content) {
        try {
            log.info("Email Subject Line: {}", content.getSubject());
            SendRawEmailRequest sendRawEmailRequest = createRawEmailRequest(content);
            SendRawEmailResult sendRawEmailResult = amazonSimpleEmailService.sendRawEmail(sendRawEmailRequest);
            log.info("Success Sent Email to {}", String.join(", ", content.getToEmail()));
            return EmailSendResult.builder().messageId(sendRawEmailResult.getMessageId()).build();
        } catch (Exception e) {
             log.error("Unable to send email to {}: ", String.join(", ", content.getToEmail()), e);
            return EmailSendResult.builder()
                .emailAddress(Strings.nullToEmpty(String.join(",", content.getToEmail())))
                .exception(e).build();
        }
    }

    private SendRawEmailRequest createRawEmailRequest(EmailContent content) throws IOException, MessagingException {
        // define body and attachment
        MimeMessage message = createMessageBody(content);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        message.writeTo(outputStream);
        return new SendRawEmailRequest()
            .withSource(content.getSource())
            .withDestinations(content.getToEmail())
            .withRawMessage(new RawMessage(ByteBuffer.wrap(outputStream.toByteArray())));
    }

    private MimeMessage createMessageBody(EmailContent content) throws MessagingException {
        Session session = Session.getDefaultInstance(new Properties());
        MimeMessage message = new MimeMessage(session);
        MimeMultipart mixed = new MimeMultipart("mixed");
        message.setContent(mixed);

        // subject
        message.setSubject(content.getSubject(), "UTF-8");

        // content wrapper
        MimeBodyPart wrap = new MimeBodyPart();
        MimeBodyPart textPart = new MimeBodyPart();
        MimeBodyPart htmlPart = new MimeBodyPart();
        textPart.setContent(content.getContentText(), "text/plain; charset=UTF-8");
        htmlPart.setContent(content.getContentHtml(), "text/html; charset=UTF-8");

        MimeMultipart messageBody = new MimeMultipart("alternative");
        messageBody.addBodyPart(textPart);
        messageBody.addBodyPart(htmlPart);
        wrap.setContent(messageBody);

        mixed.addBodyPart(wrap);
        return message;
    }
}
