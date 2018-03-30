package com.inttra.mercury.email;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.email.model.AwsJsonEmailTemplate;
import com.inttra.mercury.email.model.EmailTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class EmailTemplateParser {

    private Map<String, EmailTemplate> templates = new HashMap<>();

    @Inject
    public EmailTemplateParser() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        InputStream is = EmailTemplateParser.class.getResourceAsStream("/ExampleTemplate.txt");
        AwsJsonEmailTemplate awsJsonEmailTemplate = mapper.readValue(is, AwsJsonEmailTemplate.class);
        AwsJsonEmailTemplate.AwsEmailTemplate template = awsJsonEmailTemplate.getTemplate();

        addTemplate(EmailTemplate.builder()
            .fromEmail("xin.wang@inttra.com")
            .subject(template.getSubjectPart())
            .contentHtml(template.getHtmlPart())
            .contentText(template.getTextPart())
            .build());
    }

    public EmailTemplate getTemplate(String templateName) {
        EmailTemplate emailTemplate = templates.get(templateName);
        if (emailTemplate == null) {
            throw new IllegalArgumentException("Template not found: " + templateName);
        }
        return emailTemplate;
    }

    private void addTemplate(EmailTemplate template) {
        templates.put(template.getTemplateName(), template);
    }

}
