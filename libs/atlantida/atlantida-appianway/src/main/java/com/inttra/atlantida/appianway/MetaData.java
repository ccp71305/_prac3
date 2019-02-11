package com.inttra.atlantida.appianway;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import com.inttra.atlantida.queue.QueueMessage;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.inttra.atlantida.appianway.AppianWayConstants.DEFAULT_DATE_TIME_PATTERN;
import static com.inttra.atlantida.appianway.AppianWayConstants.Projection.PICKUP_FILENAME;
import static com.inttra.atlantida.helper.Predicates.isBlank;

@JsonDeserialize(builder = MetaData.Builder.class)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@EqualsAndHashCode
@ToString
public final class MetaData implements WorkflowAware {
    private final String messageId;
    private final String workflowId;
    private final String rootWorkflowId;
    private final String parentWorkflowId;
    private final String bucket;
    private final String fileName;
    private final String component;
    private final String exitStatus;
    @JsonFormat(pattern = DEFAULT_DATE_TIME_PATTERN)
    private final LocalDateTime timestamp;
    private Map<String, String> projections;

    private MetaData(Builder builder) {
        messageId = builder.messageId;
        workflowId = builder.workflowId;
        rootWorkflowId = builder.rootWorkflowId;
        parentWorkflowId = builder.parentWorkflowId;
        bucket = builder.bucket;
        fileName = builder.fileName;
        component = builder.component;
        exitStatus = builder.exitStatus;
        timestamp = builder.timestamp;
        projections = builder.projections;
    }

    @JsonPOJOBuilder(buildMethodName = "build", withPrefix = "set")
    public final static class Builder {

        private String messageId;
        private String workflowId;
        private String parentWorkflowId;
        private String rootWorkflowId;
        private String bucket;
        private String fileName;
        private String component;
        @JsonFormat(pattern = DEFAULT_DATE_TIME_PATTERN)
        private LocalDateTime timestamp;

        private String exitStatus;
        private Map<String, String> projections = new HashMap<>();

        protected Builder() {

        }

        public Builder(String workflowId, String parentWorkflowId,
                       String rootWorkflowId, String bucket,
                       String fileName, String component, LocalDateTime timestamp) {
            messageId = UUID.randomUUID().toString();

            this.workflowId = workflowId;
            this.parentWorkflowId = parentWorkflowId;
            this.rootWorkflowId = rootWorkflowId;
            this.bucket = bucket;
            this.fileName = fileName;
            this.component = component;
            this.timestamp = timestamp;
        }

        public Builder(MetaData metaData) {
            this.messageId = metaData.getMessageId();
            this.workflowId = metaData.getWorkflowId();
            this.parentWorkflowId = metaData.getParentWorkflowId();
            this.rootWorkflowId = metaData.getRootWorkflowId();
            this.bucket = metaData.getBucket();
            this.fileName = metaData.getFileName();
            this.component = metaData.getComponent();
            this.exitStatus = metaData.getExitStatus();
            this.timestamp = metaData.getTimestamp();
            this.projections = metaData.getProjections();
        }

        public Builder setMessageId(String messageId) {
            this.messageId = messageId;
            return this;
        }

        public Builder setWorkflowId(String workflowId) {
            this.workflowId = workflowId;
            return this;
        }

        public Builder setParentWorkflowId(String parentWorkflowId) {
            this.parentWorkflowId = parentWorkflowId;
            return this;
        }

        public Builder setRootWorkflowId(String rootWorkflowId) {
            this.rootWorkflowId = rootWorkflowId;
            return this;
        }

        public Builder setBucket(String bucket) {
            this.bucket = bucket;
            return this;
        }

        public Builder setFileName(String fileName) {
            this.fileName = fileName;
            return this;
        }

        public Builder setComponent(String component) {
            this.component = component;
            return this;
        }

        public Builder setTimestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder setExitStatus(String val) {
            this.exitStatus = val;
            return this;
        }

        public Builder setProjections(Map<String, String> map) {
            this.projections.putAll(map);
            return this;
        }

        public Builder addProjections(String key, String value) {
            this.projections.put(key, value);
            return this;
        }

        public MetaData build() {
            return new MetaData(this);
        }
    }

    @JsonIgnore
    public Optional<String> getFileType() {
        String filename = projections != null ? projections.get(AppianWayConstants.Token.FILE_TYPE) : null;
        return Optional.ofNullable(filename);
    }

    @JsonIgnore
    public Optional<String> getUploadTrackingId() {
        String filename = projections != null ? projections.get(AppianWayConstants.Projection.UPLOAD_TRACKING_ID) : null;
        return Optional.ofNullable(filename);
    }

    @JsonIgnore
    public Optional<String> getOriginalFilename() {
        String filename = projections != null ? projections.get(PICKUP_FILENAME) : null;
        return Optional.ofNullable(filename);
    }


    public static MetaData from(QueueMessage message, ObjectMapper objectMapper) {
        String messageBody = message.getBody();
        if (isBlank(messageBody)) {
            throw new IllegalArgumentException("Empty JSON content not allowed");
        }
        try {
            return objectMapper.readValue(messageBody, MetaData.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}