package com.inttra.mercury.email.service;

import com.github.jknack.handlebars.Template;
import com.inttra.mercury.email.model.EmailContent;
import com.inttra.mercury.email.model.HandlebarsEmailTemplate;
import com.inttra.mercury.email.model.EmailSendResult;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class HandlebarsTemplateEmailSender implements TemplateEmailSender {

    private SimpleEmailSender simpleEmailSender;
    private EmailTemplatesLoader emailTemplatesLoader;

    @Inject
    public HandlebarsTemplateEmailSender(SimpleEmailSender simpleEmailSender,
                                         EmailTemplatesLoader emailTemplatesLoader) {
        this.simpleEmailSender = simpleEmailSender;
        this.emailTemplatesLoader = emailTemplatesLoader;
    }

    @Override
    public EmailSendResult sendTemplateEmail(String templateName,
                                             String toEmail,
                                             String toName,
                                             Map<String, Object> vars) {

        HandlebarsEmailTemplate handlebarsEmailTemplate = emailTemplatesLoader.getTemplate(templateName);

        return simpleEmailSender.sendEmail(
            new EmailContent(
                toEmail, toName,
                evaluateTemplate(handlebarsEmailTemplate.getSource(), vars),
                evaluateTemplate(handlebarsEmailTemplate.getSubject(), vars),
                evaluateTemplate(handlebarsEmailTemplate.getContentHtml(), vars),
                evaluateTemplate(handlebarsEmailTemplate.getContentText(), vars)
            )
        );
    }

    private String evaluateTemplate(Template template, Map<String, Object> vars) {
        try {
            return Optional.ofNullable(template.apply(vars)).orElse(null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }


}