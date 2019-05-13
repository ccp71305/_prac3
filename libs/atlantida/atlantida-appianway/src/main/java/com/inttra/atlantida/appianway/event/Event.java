package com.inttra.atlantida.appianway.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import com.inttra.atlantida.appianway.AppianWayConstants;
import com.inttra.atlantida.appianway.WorkflowAware;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

@Data
@JsonDeserialize(builder = Event.Builder.class)
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
public final class Event implements WorkflowAware {
    private String eventId;
    private String runId;
    private String runTag;
    private String category;
    private String component;
    @JsonFormat(pattern = AppianWayConstants.DEFAULT_DATE_TIME_PATTERN)
    private LocalDateTime timestamp;
    private String workflowId;
    private String parentWorkflowId;
    private String rootWorkflowId;
    @JsonFormat(pattern = AppianWayConstants.DEFAULT_DATE_TIME_PATTERN)
    private LocalDateTime startTimestamp;
    @JsonFormat(pattern = AppianWayConstants.DEFAULT_DATE_TIME_PATTERN)
    private LocalDateTime endTimestamp;
    private String type;
    private String status;
    private Map<String, Object> eventContent;
    private Map<String, String> tokens;

    private Event(Builder builder) {
        this.eventId = builder.eventId;
        this.runId = builder.runId;
        this.runTag = builder.runTag;
        this.category = builder.category;
        this.component = builder.component;
        this.timestamp = builder.timestamp;
        this.workflowId = builder.workflowId;
        this.parentWorkflowId = builder.parentWorkflowId;
        this.rootWorkflowId = builder.rootWorkflowId;
        this.startTimestamp = builder.startTimestamp;
        this.endTimestamp = builder.endTimestamp;
        this.type = builder.type;
        this.status = builder.status;
        this.eventContent = builder.eventContent;
        this.tokens = builder.tokens;
    }

    @JsonPOJOBuilder(buildMethodName = "build", withPrefix = "set")
    public static class Builder {
        // Required parameters
        private String eventId;
        @JsonFormat(pattern = AppianWayConstants.DEFAULT_DATE_TIME_PATTERN)
        private LocalDateTime timestamp;
        private String workflowId;
        private String parentWorkflowId;
        private String rootWorkflowId;

        // Optional parameters
        private String runId;
        private String runTag;
        private String category;
        private String component;
        @JsonFormat(pattern = AppianWayConstants.DEFAULT_DATE_TIME_PATTERN)
        private LocalDateTime startTimestamp;
        @JsonFormat(pattern = AppianWayConstants.DEFAULT_DATE_TIME_PATTERN)
        private LocalDateTime endTimestamp;
        private String type;
        private String status;
        private Map<String, Object> eventContent;
        private Map<String, String> tokens;

        protected Builder() {
        }

        public Builder(String workflowId, String parentWorkflowId, String rootWorkflowId, String eventId, LocalDateTime timestamp) {
            this.workflowId = workflowId;
            this.parentWorkflowId = parentWorkflowId;
            this.rootWorkflowId = rootWorkflowId;
            this.timestamp = timestamp;
            this.eventId = eventId;
        }

        public Builder(Event e) {
            this.eventId = e.getEventId();
            this.workflowId = e.getWorkflowId();
            this.parentWorkflowId = e.getParentWorkflowId();
            this.rootWorkflowId = e.getRootWorkflowId();
            this.runId = e.getRunId();
            this.runTag = e.getRunTag();
            this.category = e.getCategory();
            this.component = e.getComponent();
            this.startTimestamp = e.getStartTimestamp();
            this.endTimestamp = e.getEndTimestamp();
            this.type = e.getType();
            this.status = e.getStatus();
            this.eventContent = e.getEventContent();
            this.tokens = e.getTokens();
        }

        public Builder setEventId(String eventId) {
            this.eventId = eventId;
            return this;
        }

        public Builder setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder setRunId(String val) {
            runId = val;
            return this;
        }

        public Builder setRunTag(String val) {
            runTag = val;
            return this;
        }

        public Builder setCategory(String val) {
            category = val;
            return this;
        }

        public Builder setComponent(String val) {
            component = val;
            return this;
        }

        public Builder setWorkflowId(String val) {
            workflowId = val;
            return this;
        }

        public Builder setParentWorkflowId(String val) {
            parentWorkflowId = val;
            return this;
        }

        public Builder setRootWorkflowId(String val) {
            rootWorkflowId = val;
            return this;
        }

        public Builder setType(String val) {
            type = val;
            return this;
        }

        public Builder setStatus(String val) {
            status = val;
            return this;
        }

        public Builder setStartTimestamp(LocalDateTime val) {
            startTimestamp = val;
            return this;
        }

        public Builder setEndTimestamp(LocalDateTime val) {
            endTimestamp = val;
            return this;
        }

        @JsonIgnore
        public Builder setEventContentFromJsonString(ObjectMapper mapper, String val) {
            if (val != null) {
                eventContent = fromJsonString(mapper, val, new TypeReference<Map<String, Object>>() {
                });
            }
            return this;
        }

        public Builder setEventContent(Map<String, Object> val) {
            eventContent = val;
            return this;
        }

        public Builder setTokens(Map<String, String> val) {
            tokens = val;
            return this;
        }

        public Event build() {
            return new Event(this);
        }
    }


    @JsonIgnore
    public static <T> T fromJsonString(ObjectMapper objectMapper, String jsonString, TypeReference typeReference) {
        if (Objects.isNull(jsonString) || jsonString.isEmpty()) {
            throw new IllegalArgumentException("Empty JSON content not allowed");
        }
        try {
            return objectMapper.readValue(jsonString, typeReference);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
