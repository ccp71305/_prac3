package com.inttra.mercury.email;

import com.github.jknack.handlebars.Template;
import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.email.model.EmailContent;
import com.inttra.mercury.email.model.EmailSendResult;
import com.inttra.mercury.email.model.EmailTemplate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;

import javax.inject.Inject;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
public class HandlebarsTemplateEmailSender implements TemplateEmailSender {

    private SimpleEmailSender simpleEmailSender;

    private EmailTemplateParser emailTemplateParser;

    private Map<String, Object> globalVars = new HashMap<>();

    private Set<String> whitelist = null;

    @Inject
    public HandlebarsTemplateEmailSender(SimpleEmailSender simpleEmailSender, EmailTemplateParser emailTemplateParser) {
        this.simpleEmailSender = simpleEmailSender;
        this.emailTemplateParser = emailTemplateParser;
    }

    public void send() {

        Map<String, Object> vars = new HashMap<>();
        vars.put("firstName", "xin");
        vars.put("lastName", "wang");
        vars.put("friends", Arrays.asList("Pizza", "Coke", "Burger", "Java Code"));

        sendTemplateEmail("ExampleTemplate", "xin.wang@inttra.com", "xin", vars);
    }

    @Override
    public EmailSendResult sendTemplateEmail(String templateName, String toEmail, String toName, Map<String, Object> vars) {
        EmailTemplate emailTemplate = emailTemplateParser.getTemplate(templateName);

        if (!isWhitelisted(toEmail)) {
            log.info("Skipping send of {} to {} (not whitelisted)", templateName, toEmail);
            return EmailSendResult.builder().messageId("unsent-" + RandomStringUtils.randomAlphanumeric(24)).build();
        }

        Map<String, Object> emailVars = new HashMap<>();
        emailVars.putAll(getGlobalVars());
        emailVars.putAll(vars);
        emailVars.put("email", toEmail);
        if (toName != null) {
            emailVars.put("name", toName);
        }

        return simpleEmailSender.sendEmail(
            new EmailContent<>(
                toEmail, toName,
                evaluateTemplate(emailTemplate.getFromName(), emailVars),
                evaluateTemplate(emailTemplate.getFromEmail(), emailVars),
                evaluateTemplate(emailTemplate.getSubject(), emailVars),
                evaluateTemplate(emailTemplate.getContentHtml(), emailVars),
                evaluateTemplate(emailTemplate.getContentText(), emailVars)
            )
        );
    }

    @Override
    public void addGlobalVar(String key, Object val) {
        globalVars.put(key, val);
    }

    @Override
    public void setWhitelist(Collection<String> whitelist) {
        this.whitelist = ImmutableSet.copyOf(whitelist);
    }

    public Object getGlobalVar(String key) {
        return globalVars.get(key);
    }

    public Map<String, Object> getGlobalVars() {
        return globalVars;
    }

    public boolean isWhitelisted(String email) {
        if (whitelist == null) {
            return true;
        }
        if (whitelist.contains(email)) {
            return true;
        }
        int i = email.indexOf("@");
        if (i == -1) {
            return false;
        }
        String domain = email.substring(i + 1);
        return whitelist.contains(domain);
    }

    private String evaluateTemplate(Template template, Map<String, Object> context) {
        if (template == null) {
            return null;
        }
        try {
            return template.apply(context);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}