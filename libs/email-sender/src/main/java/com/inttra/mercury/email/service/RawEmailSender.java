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
import org.apache.commons.lang3.StringUtils;

import javax.activation.DataHandler;
import javax.mail.BodyPart;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Map;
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
        return sendEmail(content, null);
    }

    public EmailSendResult sendEmail(EmailContent content, Map<String,Object> vars) {
        try {
            SendRawEmailRequest sendRawEmailRequest = createRawEmailRequest(content,vars);
            SendRawEmailResult sendRawEmailResult = amazonSimpleEmailService.sendRawEmail(sendRawEmailRequest);
            log.debug("Successfully Sent Email to {} with Subject {}", String.join(", ", content.getToEmail()), content.getSubject());
            return EmailSendResult.builder().messageId(sendRawEmailResult.getMessageId()).build();
        } catch (Exception e) {
            log.error("Failed to send email :", e);
            return EmailSendResult.builder()
                .emailAddress(Strings.nullToEmpty(String.join(",", content.getToEmail())))
                .exception(e).build();
        }
    }

    private SendRawEmailRequest createRawEmailRequest(EmailContent content, Map<String,Object> vars) throws IOException, MessagingException {
        // define body and attachment
        MimeMessage message = createMessageBody(content,vars);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        message.writeTo(outputStream);
        return new SendRawEmailRequest()
            .withSource(content.getSource())
            .withDestinations(content.getToEmail())
            .withRawMessage(new RawMessage(ByteBuffer.wrap(outputStream.toByteArray())));
    }

    private MimeMessage createMessageBody(EmailContent content, Map<String,Object> vars) throws MessagingException {
        Session session = Session.getDefaultInstance(new Properties());
        MimeMessage message = new MimeMessage(session);
        MimeMultipart mixed = new MimeMultipart("mixed");
        message.setContent(mixed);

        //from
        message.setFrom(new InternetAddress(content.getSource()));

        // subject
        message.setSubject(content.getSubject(), "UTF-8");

        // content wrapper
        MimeBodyPart wrap = new MimeBodyPart();
        MimeMultipart messageBody = new MimeMultipart("alternative");
        if (content.getContentText() != null) {
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setContent(content.getContentText(), "text/plain; charset=UTF-8");
            messageBody.addBodyPart(textPart);

        }
        if (content.getContentHtml() != null) {
            MimeBodyPart htmlPart = new MimeBodyPart();
            htmlPart.setContent(content.getContentHtml(), "text/html; charset=UTF-8");
            if(StringUtils.isNotEmpty(content.getContentHtml())) {
                if(vars != null){
                    Boolean isIncludeHTMLAttachment = (Boolean) vars.getOrDefault("IsIncludeHTMLAttachment",false);
                    if(isIncludeHTMLAttachment){
                        String inttraReferenceNumber = (String) vars.get("InttraReference");
                        ByteArrayDataSource source = new ByteArrayDataSource(content.getContentHtml().getBytes(StandardCharsets.UTF_8), "text/html; charset=UTF-8");
                        htmlPart.setDataHandler(new DataHandler(source));
                        htmlPart.setFileName("INTTRA_BKG_"+inttraReferenceNumber+".html");
                    }
                }

            }
            messageBody.addBodyPart(htmlPart);
        }
        wrap.setContent(messageBody);
        mixed.addBodyPart(wrap);
        return message;
    }
}
