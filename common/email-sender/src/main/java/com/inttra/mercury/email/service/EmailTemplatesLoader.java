package com.inttra.mercury.email.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.email.model.AwsJsonEmailTemplate;
import com.inttra.mercury.email.model.HandlebarsEmailTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class EmailTemplatesLoader {

    private Map<String, HandlebarsEmailTemplate> templates = new HashMap<>();

    public EmailTemplatesLoader() throws IOException {

        // TODO : load all files under templates directory
        loadEmailTemplates("ExampleTemplate");
    }

    public HandlebarsEmailTemplate getTemplate(String templateName) {
        HandlebarsEmailTemplate handlebarsEmailTemplate = templates.get(templateName);
        if (handlebarsEmailTemplate == null) {
            throw new IllegalArgumentException("Template not found: " + templateName);
        }
        return handlebarsEmailTemplate;
    }

    private void loadEmailTemplates(String templateName) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        InputStream is = EmailTemplatesLoader.class.getResourceAsStream("/templates/" + templateName + ".json");
        AwsJsonEmailTemplate awsJsonEmailTemplate = mapper.readValue(is, AwsJsonEmailTemplate.class);
        AwsJsonEmailTemplate.TemplateDefinition templateDefinition = awsJsonEmailTemplate.getTemplate();

        addTemplate(HandlebarsEmailTemplate.builder()
            .templateName(templateName)
            .source(awsJsonEmailTemplate.getSource())
            .subject(templateDefinition.getSubjectPart())
            .contentHtml(templateDefinition.getHtmlPart())
            .contentText(templateDefinition.getTextPart())
            .build());
    }

    private void addTemplate(HandlebarsEmailTemplate template) {
        templates.put(template.getTemplateName(), template);
    }

}
