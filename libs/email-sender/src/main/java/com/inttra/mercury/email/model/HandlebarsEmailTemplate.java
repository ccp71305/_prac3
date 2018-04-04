package com.inttra.mercury.email.model;

import com.github.jknack.handlebars.Handlebars;
import com.github.jknack.handlebars.Template;
import lombok.Builder;
import lombok.Value;

import java.io.IOException;

@Value
public class HandlebarsEmailTemplate {

    private final Handlebars HANDLEBARS = new Handlebars();

    private String templateName;

    private Template source;
    private Template subject;
    private Template contentHtml;
    private Template contentText;

    @Builder
    public HandlebarsEmailTemplate(
        String templateName,
        String source,
        String subject,
        String contentHtml,
        String contentText) throws IOException {

        if (templateName == null || source == null || subject == null || contentHtml == null || contentText == null) {
            throw new IllegalArgumentException("Aws Templates elements required");
        }
        this.templateName = templateName;
        this.source = HANDLEBARS.compileInline(source);
        this.subject = HANDLEBARS.compileInline(subject);
        this.contentHtml = HANDLEBARS.compileInline(contentHtml);
        this.contentText = HANDLEBARS.compileInline(contentText);
    }
}