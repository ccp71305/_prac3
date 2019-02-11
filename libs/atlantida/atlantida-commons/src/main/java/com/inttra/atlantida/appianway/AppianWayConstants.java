package com.inttra.atlantida.appianway;

public interface AppianWayConstants {

    String DEFAULT_DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss.SS";

    interface Events {
        String STATUS_SUCCESS = "success";
        String STATUS_FAILURE = "failure";

        String START_RUN = "startRun";
        String CLOSE_RUN = "closeRun";
        String START_WORKLOW = "startWorkflow";
        String CLOSE_WORKLOW = "closeWorkflow";
        String SYSTEM = "system";
        String RUN_POSTFIX = "Run";
    }

    interface Token {
        String MFT_ID = "mftId";
        String FILE_TYPE = "fileType";
        String INBOUND_S3_FILE_NAME = "inboundS3FileName";
        String XLOG_ID = "xlogId";
        String ORIGINAL_FILE_NAME = "originalFileName";
        String PICK_UP_QUEUE = "pickupQueue";
        String DROP_OFF_QUEUE = "dropOffQueue";
        String LOG_LOCATION = "logLocation";
        String S3_DELIVERY_FILE_NAME_TOKEN = "s3DeliveryFileName";

        String ERROR_MESSAGE = "aw-uploads-error-message";
        String UPLOAD_BATCH_SIZE = "aw-uploads-batch-size";
        String UPLOAD_TRACKING_SUCCESS = "aw-uploads-tracking-success";
        String UPLOAD_TRACKING_FAILURE = "aw-uploads-tracking-failure";
    }

    interface Projection {
        String BASE64_PICKUP_FILENAME = "base64-pickup-filename";
        String REPORT_PATH = "reportFileName";
        String REPORT_BUCKET = "reportBucket";
        String PICKUP_FILENAME = "pickupFileName";

        // derived from s3 metadata, which is lowercase
        String UPLOAD_TRACKING_ID = "aw-uploads-tracking-id";
        String INTTRA_COMPANY_ID = "aw-uploads-company-id";
        String USER_ID_ATTRIBUTE = "aw-uploads-user-id";
        String LOGIN_NAME_ATTRIBUTE = "aw-uploads-loginname";
        String FIRST_NAME_ATTRIBUTE = "aw-uploads-firstname";
        String SUR_NAME_ATTRIBUTE = "aw-uploads-surname";
    }
}
