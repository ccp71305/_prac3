package com.inttra.mercury.email.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AwsJsonEmailTemplate {

    @JsonProperty("Template")
    AwsEmailTemplate template;

    @Data
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AwsEmailTemplate {

        @JsonProperty("TemplateName")
        private String templateName;

        @JsonProperty("SubjectPart")
        private String subjectPart;

        @JsonProperty("HtmlPart")
        private String htmlPart;

        @JsonProperty("TextPart")
        private String textPart;
    }
}
