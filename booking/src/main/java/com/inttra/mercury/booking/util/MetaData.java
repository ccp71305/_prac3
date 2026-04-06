package com.inttra.mercury.booking.util;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.booking.common.event.WorkflowAware;
import com.inttra.mercury.booking.dynamodb.LocalDateTimeTypeConverter;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Singular;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@DynamoDBDocument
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
    public static final String EXIT_STATUS = "exitStatus";
    private String messageId;
    private String workflowId;
    private String rootWorkflowId;
    private String parentWorkflowId;
    private String bucket;
    private String fileName;
    private String component;
    private String exitStatus;
    @JsonFormat(pattern = Json.DEFAULT_DATE_TIME_PATTERN)
    @DynamoDBTypeConverted(converter = LocalDateTimeTypeConverter.class)
    private LocalDateTime timestamp;
    @Singular
    private Map<String, String> projections = new HashMap<>();

    //this is only a band-aid that will be ripped off as part of booking watermill integration
    //- decision taken as part of discussion on 21-09-2023 to resolve ITV issues.
    private List<TransactionParty> notificationParties = new ArrayList<>();

    @JsonIgnore
    @DynamoDBIgnore
    public String getTimestampAsString() {
        return Json.DATE_FORMATTER.format(getTimestamp());
    }

    public String toString() {
        return "com.inttra.mercury.booking.util.MetaData(messageId=" + this.getMessageId() + ", workflowId=" + this.getWorkflowId() 
                + ", rootWorkflowId=" + this.getRootWorkflowId() + ", parentWorkflowId=" + this.getParentWorkflowId()
                + ", bucket=" + this.getBucket() + ", fileName=" + this.getFileName() + ", component=" + this.getComponent()
                + ", exitStatus=" + this.getExitStatus() + ", timestamp=" + this.getTimestamp() + ", projections=" + this.getProjections() + ")";
    }
    
    public MetaData subWorkflowClone() {
       return MetaData.builder()
               .messageId(messageId)
               .rootWorkflowId(rootWorkflowId)
               .parentWorkflowId(rootWorkflowId)
               .bucket(bucket)
               .fileName(fileName)
               .component(component)
               .exitStatus(exitStatus)
               .timestamp(timestamp)
               .projections(projections)
               .build();
    }

    public static class Projection {
        public static final String MESSAGE_TYPE = "MessageType";
        public static final String RELEASE_VERSION = "ReleaseVersion";
        public static final String INTEGRATION_PROFILE_ID = "integrationProfileId";
        public static final String INTEGRATION_PROFILE_FORMAT_ID = "integrationProfileFormatId";
        public static final String INTERCHANGE_CONTROL_REFERENCENUMBER = "interchangeControlReferenceNumber";
        public static final String DOCUMENT_CONTROL_NUMBER = "documentControlNumber";
        public static final String MFT_ID = "mftId";
        public static final String FORMAT_ID = "formatId";
        public static final String TARGET_ID = "targetId";
        public static final String TARGET_TYPE = "targetType";
        public static final String CONTEXT_CODE = "contextCode";
        public static final String CANONICAL_JSON = "canonicalJson";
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
        public static final String FILE_TOKEN_REGION = "fileNameToken.regionName";
        public static final String FILE_TOKEN_SUBMITTERID = "fileNameToken.submitterId";
        public static final String FILE_TOKEN_CARRIERID = "fileNameToken.carrierId";
        public static final String FILE_TOKEN_INTTRAREF = "fileNameToken.inttraRef";
        public static final String FILE_TOKEN_SHIPMENTID = "fileNameToken.shipmentId";
        public static final String FILE_TOKEN_CONTRACT_NUMBER = "fileNameToken.contractNumber";
        public static final String REPROCESS = "reprocess";
        public static final String DISTRIBUTOR_REST = "distributorRest";
        public static final String SUBSCRIPTION_ID = "subscriptionId";
        public static final String ORIGINAL_IB_WORKSPACE_FILE = "originalInboundWorkspaceFile";
        public static final String ORIGINAL_FILENAME = "originalFileName";
        public static final String IS_NON_INTTRA_BOOKING = "isNonInttraBooking";
        public static final String APERAK_ACTION = "aperakAction";
        
        public static final String INBOUND_S3_FILENAME = "inboundS3FileName";
        public static final String XLOG_ID = "xlogId";
    }
    
}

