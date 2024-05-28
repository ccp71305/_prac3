package com.inttra.mercury.visibility.inbound.email;

import com.amazonaws.services.simpleemail.AmazonSimpleEmailService;
import com.amazonaws.services.simpleemail.model.RawMessage;
import com.amazonaws.services.simpleemail.model.SendRawEmailRequest;
import com.amazonaws.services.simpleemail.model.SendRawEmailResult;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.inbound.config.EmailSenderConfig;
import com.inttra.mercury.visibility.inbound.config.VisibilityInboundApplicationConfig;
import lombok.extern.slf4j.Slf4j;

import jakarta.activation.DataHandler;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Properties;

@Slf4j
@Singleton
public class EmailSender {
    private final DateTimeFormatter BASIC_DATE_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private final AmazonSimpleEmailService amazonSimpleEmailService;
    private final EmailSenderConfig emailSenderConfig;

    @Inject
    public EmailSender(AmazonSimpleEmailService amazonSimpleEmailService,
                       VisibilityInboundApplicationConfig visibilityInboundApplicationConfig) {
        this.amazonSimpleEmailService = amazonSimpleEmailService;
        this.emailSenderConfig = visibilityInboundApplicationConfig.getEmailSenderConfig();
    }

    public boolean sendReport(String to, String subject, String body, List<String> report) {
        try {
            SendRawEmailRequest sendRawEmailRequest = createRawEmailRequest(emailSenderConfig.getSourceEmail(), to, subject, body, report);
            SendRawEmailResult sendRawEmailResult = amazonSimpleEmailService.sendRawEmail(sendRawEmailRequest);
            log.debug("Successfully Sent Email to {} with Subject {}", to, subject);
            return true;
        } catch (Exception e) {
            throw new ProcessingException("Could not send email", e);
        }
    }

    private SendRawEmailRequest createRawEmailRequest(String from,
                                                      String to,
                                                      String subject,
                                                      String body,
                                                      List<String> report) throws IOException, MessagingException {
        MimeMessage message = createMessageBody(from, subject, body, report);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        message.writeTo(outputStream);
        return new SendRawEmailRequest()
                .withSource(from)
                .withDestinations(to)
                .withRawMessage(new RawMessage(ByteBuffer.wrap(outputStream.toByteArray())));
    }

    private MimeMessage createMessageBody(String from,
                                          String subject,
                                          String body,
                                          List<String> report) throws MessagingException {
        Session session = Session.getDefaultInstance(new Properties());
        MimeMessage message = new MimeMessage(session);
        MimeMultipart mixed = new MimeMultipart("mixed");
        message.setContent(mixed);

        //from
        message.setFrom(new InternetAddress(from));

        // subject
        message.setSubject(subject, "UTF-8");

        // content wrapper
        MimeBodyPart wrap = new MimeBodyPart();
        MimeMultipart messageBody = new MimeMultipart("alternative");

        // body
        if(body != null){
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setContent(body, "text/plain; charset=UTF-8");
            messageBody.addBodyPart(textPart);
        }

        if (report != null) {
            String attachment = String.join("\n", report);
            MimeBodyPart csvPart = new MimeBodyPart();
            csvPart.setContent("see attached report for latest set of errors", "text/csv; charset=UTF-8");

            ByteArrayDataSource source = new ByteArrayDataSource(attachment.getBytes(StandardCharsets.UTF_8), "text/csv; charset=UTF-8");
            csvPart.setDataHandler(new DataHandler(source));
            csvPart.setFileName("INTTRA_CE_ERROR_" + LocalDateTime.now().format(BASIC_DATE_TIME) + ".csv");

            messageBody.addBodyPart(csvPart);
        }
        wrap.setContent(messageBody);
        mixed.addBodyPart(wrap);
        return message;
    }
}
