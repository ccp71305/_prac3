package com.inttra.mercury.visibility.processor.messaging.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.visibility.util.Json;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public final class MetaData {
    private String messageId;
    private String workflowId;
    private String rootWorkflowId;
    private String parentWorkflowId;
    private String bucket;
    private String fileName;
    private String component;
    private String exitStatus;

    @JsonFormat(pattern = Json.DEFAULT_DATE_TIME_PATTERN)
    private LocalDateTime timestamp;
    private Map<String, String> projections = new HashMap<>();

    public static MetaData parseJson(String jsonString) {
        return Json.fromJsonString(jsonString, MetaData.class);
    }

    public String toJsonString() {
        return Json.toJsonString(this);
    }

    @JsonIgnore
    public String getTimestampAsString() {
        return Json.DATE_FORMATTER.format(getTimestamp());
    }
}
