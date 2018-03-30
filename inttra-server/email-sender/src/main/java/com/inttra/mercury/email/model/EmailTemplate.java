package com.inttra.mercury.email.model;

import com.github.jknack.handlebars.Handlebars;
import com.github.jknack.handlebars.Template;
import lombok.Builder;
import lombok.Value;

import java.io.IOException;

@Value
public class EmailTemplate extends EmailContent<Template> {

    private final Handlebars HANDLEBARS = new Handlebars();

    private String templateName;

    @Builder
    public EmailTemplate(
        String templateName,
        String fromName,
        String fromEmail,
        String subject,
        String contentHtml,
        String contentText) throws IOException {

        this.templateName = templateName;
        this.fromName = HANDLEBARS.compileInline(fromName);
        this.fromEmail = HANDLEBARS.compileInline(fromEmail);
        this.subject = HANDLEBARS.compileInline(subject);
        this.contentHtml = HANDLEBARS.compileInline(contentHtml);
        this.contentText = HANDLEBARS.compileInline(contentText);
    }
}