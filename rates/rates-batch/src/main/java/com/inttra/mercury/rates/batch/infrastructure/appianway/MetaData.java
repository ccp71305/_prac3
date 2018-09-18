package com.inttra.mercury.rates.batch.infrastructure.appianway;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.isBlank;


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_EMPTY)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class MetaData implements WorkflowAware {
    public static final String EXIT_STATUS_SUCCESS = "success";
    public static final String EXIT_STATUS_FAILURE = "failure";

    public static class Projection {
        public static final String PICKUP_FILENAME = "pickupFileName";
        public static final String REPORT_PATH = "reportFileName";
        public static final String REPORT_BUCKET = "reportBucket";
    }

    private String messageId;
    private String workflowId;
    private String rootWorkflowId;
    private String parentWorkflowId;
    private String bucket;
    private String fileName;
    private String exitStatus;
    private String component;
    @JsonFormat(pattern = Event.DEFAULT_DATE_TIME_PATTERN)
    private LocalDateTime timestamp;

    private Map<String, String> projections;

    @JsonIgnore
    public Optional<String> getOriginalFilename() {
        String filename = projections != null ? projections.get(Projection.PICKUP_FILENAME) : null;
        return Optional.ofNullable(filename);
    }

    public static MetaData from(Message message, ObjectMapper objectMapper) {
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