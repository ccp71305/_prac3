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
        String S3_DELIVERY_FILE_NAME_TOKEN = "s3DeliveryFileName";
        String BATCH_SIZE = "batchSize";
        String ERROR_MESSAGE = "errorMessage";
    }

    interface Projection {
        String PICKUP_FILENAME = "aw-uploads-pickupFileName";
        String REPORT_PATH = "aw-uploads-reportFileName";
        String REPORT_BUCKET = "aw-uploads-reportBucket";
        String COMMAND = "aw-uploads-command";
        String UPLOAD_TRACKING_ID = "aw-uploads-upload-tracking-id";
        String INTTRA_COMPANY_ID = "aw-uploads-company-id";
        String USER_ID_ATTRIBUTE = "aw-uploads-user-id";
        String LOGIN_NAME_ATTRIBUTE = "aw-uploads-loginname";
        String FIRST_NAME_ATTRIBUTE = "aw-uploads-firstname";
        String SUR_NAME_ATTRIBUTE = "aw-uploads-surname";
    }
}
