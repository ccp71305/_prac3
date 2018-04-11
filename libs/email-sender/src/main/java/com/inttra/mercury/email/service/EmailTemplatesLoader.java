package com.inttra.mercury.email.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Singleton;
import com.inttra.mercury.email.model.AwsJsonEmailTemplate;
import com.inttra.mercury.email.model.HandlebarsEmailTemplate;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Singleton
public class EmailTemplatesLoader {

    private Map<String, HandlebarsEmailTemplate> templates = new HashMap<>();

    public EmailTemplatesLoader() throws Exception {
        loadEmailTemplates();
    }

    public HandlebarsEmailTemplate getTemplate(String templateName) {
        HandlebarsEmailTemplate handlebarsEmailTemplate = templates.get(templateName);
        if (handlebarsEmailTemplate == null) {
            throw new IllegalArgumentException("Template not found: " + templateName);
        }
        return handlebarsEmailTemplate;
    }

    private void loadEmailTemplates() throws Exception {
        log.info("Loading templates from /templates under classpath");
        List<String> fileNames = findTemplateNames();

        for (String fileName : fileNames) {
            try (InputStream inputStream = EmailTemplatesLoader.class.getResourceAsStream("/templates/" + fileName)) {
                ObjectMapper mapper = new ObjectMapper();
                AwsJsonEmailTemplate awsJsonEmailTemplate = mapper.readValue(inputStream, AwsJsonEmailTemplate.class);
                AwsJsonEmailTemplate.TemplateDefinition templateDefinition = awsJsonEmailTemplate.getTemplate();

                addTemplate(HandlebarsEmailTemplate.builder()
                    .templateName(templateDefinition.getTemplateName())
                    .source(awsJsonEmailTemplate.getSource())
                    .subject(templateDefinition.getSubjectPart())
                    .contentHtml(templateDefinition.getHtmlPart())
                    .contentText(templateDefinition.getTextPart())
                    .build());
            } catch (Exception e) {
                log.error("Unable to find template", e);
                throw e;
            }
        }
    }

    private List<String> findTemplateNames() throws Exception {
        List<String> fileNames = new ArrayList<>();
        try (InputStream inputStream = EmailTemplatesLoader.class.getResourceAsStream("/templates");
             BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream))) {

            String fileName;
            while ((fileName = bufferedReader.readLine()) != null) {
                fileNames.add(fileName);
            }
        } catch (Exception e) {
            log.error("Unable to find templates directory under classpath", e);
            throw e;
        }
        return fileNames;
    }

    private void addTemplate(HandlebarsEmailTemplate template) {
        templates.put(template.getTemplateName(), template);
    }

}
