package com.inttra.mercury.txtracking.service;

public class EventStoreConstants {

    public static final String META_DATA = "eventContent";
    public static final String META_DATA_PICKUP_FILENAME = "eventContent.projections.pickupFileName";
    public static final String META_DATA_EXIT_STATUS = "eventContent.exitStatus";
    public static final String META_DATA_BUCKET = "eventContent.bucket";
    public static final String META_DATA_FILENAME = "eventContent.fileName";
    public static final String META_DATA_EDIID = "eventContent.projections.ediId";
    public static final String META_DATA_INTERCHANGECONTRLNUMBER = "eventContent.projections.interchangeControlReferenceNumber";
    public static final String META_INTEGRATION_PROFILE_ID = "eventContent.projections.integrationProfileId";

    public static final String META_DATA_CONTEXT_CODE = "eventContent.projections.contextCode";
    public static final String META_DATA_INTEGRATION_PROFILE_NAME = "integrationProfile.name";
    public static final String META_DATA_MESSAGE_TYPE = "eventContent.projections.MessageType";

    public static final String TOKENS = "tokens";
    public static final String TOKENS_DELIVERY_FILE_NAME = "tokens.deliveryFileName";

    public static final String COMPONENT = "component";
    public static final String ROOT_WORKFLOW_ID = "rootWorkflowId";
    public static final String PARENT_WORKFLOW_ID = "parentWorkflowId";
    public static final String WORKFLOW_ID = "workflowId";
    public static final String RUN_ID = "runId";
    public static final String TIMESTAMP = "timestamp";
    public static final String START_TIMESTAMP = "startTimestamp";
    public static final String END_TIMESTAMP = "endTimestamp";
    public static final String TYPE = "type";

    public static final String START_WORKFLOW_TYPE_VAL = "startWorkflow";
    public static final String CLOSE_WORKFLOW_TYPE_VAL = "closeWorkflow";
    public static final String START_RUN_VAL = "startRun";
    public static final String CLOSE_RUN_VAL = "closeRun";
    public static final String SUCCESS_EXIT_STATUS = "success";
    public static final String DISTRIBUTOR_COMPONENT = "distributor";

    public static final String AGGREGATION_TERMS = "distinct_root_worflow";

}

