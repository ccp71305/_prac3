package com.inttra.mercury.email.model;

import com.github.jknack.handlebars.EscapingStrategy;
import com.github.jknack.handlebars.Handlebars;
import com.github.jknack.handlebars.Options;
import com.github.jknack.handlebars.Template;
import com.github.jknack.handlebars.helper.StringHelpers;
import com.google.common.base.Objects;
import lombok.Builder;
import lombok.Value;

import java.io.IOException;
import java.util.List;

@Value
public class HandlebarsEmailTemplate {

    private final Handlebars HANDLEBARS = new Handlebars().with(EscapingStrategy.NOOP);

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
        HANDLEBARS.registerHelpers(StringHelpers.class);
        HANDLEBARS.registerHelpers(new HandlebarsSelfDefinedExpressionHelpers());
    }

    public static class HandlebarsSelfDefinedExpressionHelpers {

        public CharSequence equals(final Object obj1, final Options options) throws IOException {
            Object obj2 = options.param(0);
            if (obj2 != null && obj2.getClass().isEnum()) {
                Enum<?> e = (Enum) obj2;
                return Objects.equal(obj1, e.name()) ? options.fn() : options.inverse();
            } else {
                return Objects.equal(obj1, obj2) ? options.fn() : options.inverse();
            }
        }

        public CharSequence isNotEmpty(final Object obj, final Options options) throws IOException {
            if (obj != null && obj instanceof List) {
                List list = (List) obj;
                return !list.isEmpty() ? options.fn() : options.inverse();
            } else {
                return options.inverse();
            }
        }

    }
}