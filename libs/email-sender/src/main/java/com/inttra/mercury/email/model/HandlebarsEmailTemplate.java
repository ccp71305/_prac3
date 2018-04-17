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
        String sourceTemplateExpression,
        String subjectTemplateExpression,
        String contentHtmlTemplateExpression,
        String contentTextTemplateExpression) throws IOException {

        if (templateName == null || sourceTemplateExpression == null
            || subjectTemplateExpression == null || contentTextTemplateExpression == null) {
            throw new IllegalArgumentException("Aws Templates elements required");
        }
        this.templateName = templateName;
        this.source = HANDLEBARS.compileInline(sourceTemplateExpression);
        this.subject = HANDLEBARS.compileInline(subjectTemplateExpression);
        this.contentText = HANDLEBARS.compileInline(contentTextTemplateExpression);
        if (contentHtmlTemplateExpression != null) {
            this.contentHtml = HANDLEBARS.compileInline(contentHtmlTemplateExpression);
        } else {
            this.contentHtml = null;
        }

    }
}