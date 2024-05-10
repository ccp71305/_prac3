package com.inttra.mercury.txtracking.report;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.model.RawMessage;
import com.amazonaws.services.simpleemail.model.SendRawEmailRequest;
import com.amazonaws.services.simpleemail.model.SendRawEmailResult;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import jakarta.activation.DataHandler;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.UUID;

@Slf4j
public class EmailSender {
    private final AmazonSimpleEmailService amazonSimpleEmailService;

    @Inject
    public EmailSender(AmazonSimpleEmailService amazonSimpleEmailService) {
        this.amazonSimpleEmailService = amazonSimpleEmailService;
    }

    public boolean sendReport(String from, String to, String subject, String content) {
        try {
            SendRawEmailRequest sendRawEmailRequest = createRawEmailRequest(from, to, subject, content);
            SendRawEmailResult sendRawEmailResult = amazonSimpleEmailService.sendRawEmail(sendRawEmailRequest);
            log.debug("Successfully Sent Email to {} with Subject {}", to, subject);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Could not send email", e);
        }
    }

    private SendRawEmailRequest createRawEmailRequest(String from,
                                                      String to,
                                                      String subject,
                                                      String content) throws IOException, MessagingException {
        MimeMessage message = createMessageBody(from, to, subject, content);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        message.writeTo(outputStream);
        return new SendRawEmailRequest()
                .withSource(from)
                .withDestinations(to)
                .withRawMessage(new RawMessage(ByteBuffer.wrap(outputStream.toByteArray())));
    }

    private MimeMessage createMessageBody(String from,
                                          String to,
                                          String subject,
                                          String attachment) throws MessagingException {
        Session session = Session.getDefaultInstance(new Properties());
        MimeMessage message = new MimeMessage(session);
        MimeMultipart mixed = new MimeMultipart("mixed");
        message.setContent(mixed);

        //from
        message.setFrom(new InternetAddress(from));

        //to
        message.setRecipients(Message.RecipientType.TO, to);

        // subject
        message.setSubject(subject, "UTF-8");

        // content wrapper
        MimeBodyPart wrap = new MimeBodyPart();
        MimeMultipart messageBody = new MimeMultipart("alternative");

        MimeBodyPart csvPart = new MimeBodyPart();
        csvPart.setContent("see attached report for latest set of errors", "text/csv; charset=UTF-8");

        ByteArrayDataSource source = new ByteArrayDataSource(attachment.getBytes(StandardCharsets.UTF_8), "text/csv; charset=UTF-8");
        csvPart.setDataHandler(new DataHandler(source));
        csvPart.setFileName(UUID.randomUUID() + ".csv");
        messageBody.addBodyPart(csvPart);
        wrap.setContent(messageBody);
        mixed.addBodyPart(wrap);
        return message;
    }
}
