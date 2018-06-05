package com.inttra.mercury.booking.util;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import com.inttra.mercury.booking.common.event.WorkflowAware;
import com.inttra.mercury.booking.util.Json;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Singular;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetaData implements WorkflowAware {

    public static final String EXIT_STATUS_SUCCESS = "success";
    public static final String EXIT_STATUS_FAILURE = "failure";
    public static final String EXIT_STATUS_SCHEDULED_FOR_RETRY = "scheduledForRetry";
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
    @Singular
    private Map<String, String> projections = new HashMap<>();

    @JsonIgnore
    public String getTimestampAsString() {
        return Json.DATE_FORMATTER.format(getTimestamp());
    }

    public static class Projection {
        public static final String MESSAGE_TYPE = "MessageType";
        public static final String RELEASE_VERSION = "ReleaseVersion";
        public static final String INTEGRATION_PROFILE_ID = "integrationProfileId";
        public static final String INTEGRATION_PROFILE_FORMAT_ID = "integrationProfileFormatId";
        public static final String INTERCHANGE_CONTROL_REFERENCENUMBER = "interchangeControlReferenceNumber";
        public static final String MFT_ID = "mftId";
        public static final String FORMAT_ID = "formatId";
        public static final String TARGET_ID = "targetId";
        public static final String TARGET_TYPE = "targetType";
        public static final String CONTEXT_CODE = "contextCode";
        public static final String RECIPIENT_EMAIL_ID = "recipientEmailId";
        public static final String EDIID = "ediId";
        public static final String PICKUP_FILENAME = "pickupFileName";
        public static final String OUTBOUND_INTEGRATION_PROFILE_ID = "outboundIntegrationProfileId";
        public static final String OUTBOUND_INTEGRATION_PROFILE_FORMAT_ID = "outboundIntegrationProfileFormatId";
        public static final String OUTBOUND_FORMAT_ID = "outboundFormatId";
        public static final String OUTBOUND_EDI_ID = "outboundEdiId";
        public static final String SUBMITTER_ID = "submitterId";
        public static final String SUBMITTER_HEADER = "submitterHeader";
        public static final String FILE_CREATED_TIME = "s3EventCreationTime";
        public static final String DISPATCHER_RECEIVED_TIME = "dispatcherStartRunTime";
        public static final String S3_EVENT_CREATED_TIME = "s3EventCreationTime";

    }
}

