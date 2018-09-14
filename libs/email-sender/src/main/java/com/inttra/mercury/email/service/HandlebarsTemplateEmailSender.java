package com.inttra.mercury.email.service;

import com.github.jknack.handlebars.Template;
import com.google.inject.Singleton;
import com.inttra.mercury.email.model.EmailContent;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.model.HandlebarsEmailTemplate;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class HandlebarsTemplateEmailSender implements TemplateEmailSender {

    private SimpleEmailSender simpleEmailSender;
    private RawEmailSender rawEmailSender;
    private EmailTemplatesLoader emailTemplatesLoader;

    @Inject
    public HandlebarsTemplateEmailSender(SimpleEmailSender simpleEmailSender,
                                         RawEmailSender rawEmailSender,
                                         EmailTemplatesLoader emailTemplatesLoader) {
        this.simpleEmailSender = simpleEmailSender;
        this.rawEmailSender = rawEmailSender;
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
                new String[]{toEmail},
                evaluateTemplate(handlebarsEmailTemplate.getSource(), vars).orElse(null),
                evaluateTemplate(handlebarsEmailTemplate.getSubject(), vars).orElse(null),
                evaluateTemplate(handlebarsEmailTemplate.getContentHtml(), vars).orElse(null),
                evaluateTemplate(handlebarsEmailTemplate.getContentText(), vars).orElse(null)
            )
        );
    }

    @Override
    public EmailSendResult sendTemplateEmail(String templateName,
                                             List<String> toEmails,
                                             Map<String, Object> vars) {
        HandlebarsEmailTemplate handlebarsEmailTemplate = emailTemplatesLoader.getTemplate(templateName);
        EmailContent content = new EmailContent(
            toEmails.toArray(new String[toEmails.size()]),
            evaluateTemplate(handlebarsEmailTemplate.getSource(), vars).orElse(null),
            evaluateTemplate(handlebarsEmailTemplate.getSubject(), vars).orElse(null),
            evaluateTemplate(handlebarsEmailTemplate.getContentHtml(), vars).orElse(null),
            evaluateTemplate(handlebarsEmailTemplate.getContentText(), vars).orElse(null)
        );

        return rawEmailSender.sendEmail(content);
    }

    private Optional<String> evaluateTemplate(Template template, Map<String, Object> vars) {
        if (template == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(template.apply(vars));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }


}