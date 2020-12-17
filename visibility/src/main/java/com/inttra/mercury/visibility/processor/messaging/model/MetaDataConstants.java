package com.inttra.mercury.visibility.processor.messaging.model;

public final class MetaDataConstants {
    public static final String EXIT_STATUS_SUCCESS = "success";
    public static final String EXIT_STATUS_FAILURE = "failure";
    public static final String EXIT_STATUS_SCHEDULED_FOR_RETRY = "scheduledForRetry";

    // Constants for MetaData Projections map
    public static final String MFT_ID = "mftId";
    public static final String DISPATCHER_RECEIVED_TIME = "dispatcherStartRunTime";
    public static final String S3_EVENT_CREATED_TIME = "s3EventCreationTime";
    public static final String PICKUP_FILENAME = "pickupFileName";
    public static final String FILE_TYPE = "fileType";
    public static final String XLOG_ID = "xlogId";
    public static final String INBOUND_S3_FILENAME = "inboundS3FileName";
    public static final String ORIGINAL_FILENAME = "originalFileName";
    public static final String EDIID = "ediId";
    public static final String SUBMITTER_ID = "submitterId";
    public static final String SUBMITTER_HEADER = "submitterHeader";
    public static final String INTEGRATION_PROFILE_ID = "integrationProfileId";
    public static final String INTEGRATION_PROFILE_FORMAT_ID = "integrationProfileFormatId";
    public static final String INTERCHANGE_CONTROL_REFERENCENUMBER = "interchangeControlReferenceNumber";
    public static final String DOCUMENT_CONTROL_NUMBER = "documentControlNumber";
    public static final String FORMAT_ID = "formatId";
    public static final String CONTEXT_CODE = "contextCode";
    public static final String FORMAT_CODE = "formatCode";
    public static final String CANONICAL_JSON = "canonicalJson";
    public static final String RECIPIENT_EMAIL_ID = "recipientEmailId";
    public static final String TARGET_ID = "targetId";
    public static final String TARGET_TYPE = "targetType";
    public static final String OUTBOUND_INTEGRATION_PROFILE_ID = "outboundIntegrationProfileId";
    public static final String OUTBOUND_INTEGRATION_PROFILE_FORMAT_ID = "outboundIntegrationProfileFormatId";
    public static final String OUTBOUND_FORMAT_ID = "outboundFormatId";
    public static final String OUTBOUND_EDI_ID = "outboundEdiId";
    public static final String UNSTREAMED_REQUESTED = "unstreamedRequested";
    public static final String INFTPFILEPICKUPTIME = "inftpfilepickuptime";
}

