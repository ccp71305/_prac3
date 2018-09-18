package com.inttra.mercury.rates.batch.infrastructure.appianway;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Event implements WorkflowAware {
    public static final String DEFAULT_DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss.SS";

    private final String eventId;
    private final String runId;
    private final String runTag;
    private final String category;
    private final String component;
    @JsonFormat(pattern = DEFAULT_DATE_TIME_PATTERN)
    private final LocalDateTime timestamp;
    private final String workflowId;
    private final String parentWorkflowId;
    private final String rootWorkflowId;
    @JsonFormat(pattern = DEFAULT_DATE_TIME_PATTERN)
    private final LocalDateTime startTimestamp;
    @JsonFormat(pattern = DEFAULT_DATE_TIME_PATTERN)
    private final LocalDateTime endTimestamp;
    private final String type;
    private final String status;
    private final Map<String, Object> eventContent;
    private final Map<String, String> tokens;
}
