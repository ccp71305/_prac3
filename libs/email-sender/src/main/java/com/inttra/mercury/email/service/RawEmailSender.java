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

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileWriter;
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
            // define body and attachment
            MimeMessage message = createMessageBody(content);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            message.writeTo(outputStream);
            SendRawEmailRequest rawEmailRequest = new SendRawEmailRequest()
                .withSource(content.getSource())
                .withDestinations(content.getToEmail())
                .withRawMessage(new RawMessage(ByteBuffer.wrap(outputStream.toByteArray())));

            SendRawEmailResult sendRawEmailResult = amazonSimpleEmailService.sendRawEmail(rawEmailRequest);
            return EmailSendResult.builder().messageId(sendRawEmailResult.getMessageId()).build();
        } catch (Exception e) {
             log.error("Unable to send email: ", e);
            return EmailSendResult.builder()
                .emailAddress(Strings.nullToEmpty(String.join(",", content.getToEmail())))
                .exception(e).build();
        }
    }

    private MimeMessage createMessageBody(EmailContent content) throws Exception {
        Session session = Session.getDefaultInstance(new Properties());
        MimeMessage message = new MimeMessage(session);
        MimeMultipart mixed = new MimeMultipart("mixed");
        message.setContent(mixed);

        // attachment
        MimeBodyPart attachment = createAttachment(content);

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

        // add content wrapper and attachment
        mixed.addBodyPart(wrap);
        //mixed.addBodyPart(attachment);
        return message;
    }

    private MimeBodyPart createAttachment(EmailContent content) throws IOException, MessagingException {
        File temp = File.createTempFile("temp-", ".html");
        DataSource dataSource = new FileDataSource(temp);
        temp.deleteOnExit();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(temp))) {
            writer.write(content.getContentHtml());
        } catch (Exception e) {
            log.error("Unable to write file", e);
        }
        MimeBodyPart mimeBodyPart = new MimeBodyPart();
        mimeBodyPart.setDataHandler(new DataHandler(dataSource));
        mimeBodyPart.setFileName(dataSource.getName());
        return mimeBodyPart;
    }
}
