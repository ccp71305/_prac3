package com.inttra.mercury.booking.common.event;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.util.Json;
import com.inttra.mercury.booking.util.MetaData;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Singleton
public class EventGenerator {

    private static final String START_RUN = "startRun";
    private static final String CLOSE_RUN = "closeRun";
    private static final String START_WORKLOW = "startWorkflow";
    private static final String CLOSE_WORKLOW = "closeWorkflow";
    public static final String DROP_OFF_QUEUE = "dropOffQueue";
    private static final String PICK_UP_QUEUE = "pickupQueue";
    private static final String SYSTEM = "system";
    private static final String STATUS_SUCCESS = "success";
    private static final String STATUS_FAILURE = "failure";
    private static final String RUN_POSTFIX = "Run";
    
    
    public static final String TOKEN_INTTRA_REFERENCE_NUMBER = "inttraReferenceNumber";
    public static final String TOKEN_BOOKING_ID = "bookingId";
    public static final String TOKEN_BOOKING_SEQUNCE_NR = "sequenceNr";
    public static final String TOKEN_SHIPMENT_ID = "shipmentId";
    public static final String TOKEN_CARRIER_REF = "carrierReferenceNumber";
    public static final String TOKEN_SHIPPER_REF = "shipperReferenceNumber";
    public static final String TOKEN_FORWARDER_REF = "forwardersReferenceNumber";

    public static final String TOKEN_BOOKER_COMPANY_ID = "bookerId";
    public static final String TOKEN_BOOKER_NAME = "bookerName";
    public static final String TOKEN_SHIPPER_ID = "shipperId";
    public static final String TOKEN_SHIPPER_NAME = "shipperName";
    public static final String TOKEN_FORWARDER_ID = "forwarderId";
    public static final String TOKEN_FORWARDER_NAME = "forwarderName";
    public static final String TOKEN_CARRIER_ID = "carrierId";
    public static final String TOKEN_CARRIER_NAME = "carrierName";
    public static final String TOKEN_CHANNEL = "channel";
    public static final String TOKEN_USER = "user";
    public static final String TOKEN_STATE = "state";
    public static final String TOKEN_FROM_STATE = "fromState";

    public static final String TOKEN_SUBSCRIPTION = "subscription";
    public static final String TOKEN_SUBSCRIPTION_EDI = "subscriptionEdi";
    public static final String TOKEN_SUBSCRIPTION_EMAILS = "subscriptionEmails";
    public static final String TOKEN_EMAIL_SEND_FAILURES = "emailSendFailures";
    
    public static final String TOKEN_PUSHNOTIFICATION_EMAILS = "pushNotificationEmails";
    public static final String TOKEN_BUSINESS_ERROR_EMAILS = "businessErrorEmails";

    public static final String TOKEN_NOTIFYME_EMAILS = "notifyMeEmails";

    public static final String TOKEN_ERRORS = "tokenErrors";
    public static final String TOKEN_WARNINGS = "tokenWarnings";
    public static final String TOKEN_GLOBAL_ID = "globalId";
    public static final String TOKEN_COUNTRY = "country";
    public static final String TOKEN_EDI_ID = "ediId";
    public static final String TOKEN_CONTRACT_CREATION_DATE = "contractCreationDate";

    public static final String TOKEN_OUTBOUND_JSON_FILE = "outboundJsonFile";
    public static final String TOKEN_INTEGRATION_PROFILE_FORMAT_ID = "integrationProfileFormatId";
    
    public static final String TOKEN_IGNORED = "ignored";
    public static final String TOKEN_SPLIT = "split";
    
    public static final String TOKEN_NON_INTTRA_BOOKING = "nonInttraBooking";
    public static final String TOKEN_PARTNER_INTEGRATOR = "partnerIntegrator";
    
    public static final String RR_ALERT_REPLENISH_AT = "replenishAt";
    public static final String RR_ALERT_NEXT_NUMBER = "nextNumber";
    public static final String RR_ALERT_INTTRA_COMPANY_ID = "inttraCompanyId";
    public static final String RR_ALERT_GROUP_NAME = "groupName";
    public static final String TOKEN_VIA_EXTERNAL_LINK = "isViaExternalLink";
    public static final String TOKEN_SUBSCRIPTION_COMPANY_ID = "subscriptionCompanyId";
    public static final String TOKEN_SUBSCRIPTION_ACTIONS = "subscriptionActions";

    private final Clock clock;

    @Inject
    public EventGenerator() {
        this.clock = Clock.systemUTC();
    }

    public Event getStartWorkflowEvent(final WorkflowAware workflowAware,
                                       final String content,
                                       final String componentName,
                                       final boolean success) {
        return eventFromWorkflowAware(workflowAware)
                .setCategory(SYSTEM)
                .setComponent(componentName)
                .setType(START_WORKLOW)
                .setStartTimestamp(LocalDateTime.now(clock))
                .setEventContentFromJsonString(content)
                .setStatus(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .build();
    }

    public Event getCloseWorkflowEvent(final WorkflowAware workflowAware,
                                       final String componentName,
                                       final boolean success) {
        return eventFromWorkflowAware(workflowAware)
                .setCategory(SYSTEM)
                .setComponent(componentName)
                .setType(CLOSE_WORKLOW)
                .setStartTimestamp(LocalDateTime.now(clock))
                .setStatus(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .build();
    }
    
    public Event getStartRunEvent(final WorkflowAware workflowAware,
                                  final String runId,
                                  final String content,
                                  final String componentName,
                                  final String queueUrl) {

        HashMap tokens = new HashMap<>();
        tokens.put(PICK_UP_QUEUE, queueUrl);

        return eventFromWorkflowAware(workflowAware)
                .setCategory(SYSTEM)
                .setComponent(componentName)
                .setRunTag(componentName + RUN_POSTFIX)
                .setType(START_RUN)
                .setRunId(runId)
                .setEventContentFromJsonString(content)
                .setStartTimestamp(LocalDateTime.now(clock))
                .setTokens(tokens)
                .build();
    }


    public Event getCloseRunEvent(final Event startRunEvent,
                                  final MetaData metadata,
                                  final boolean success,
                                  final Map<String, String> tokens) {
        return eventFromWorkflowAware(startRunEvent)
                .setCategory(SYSTEM)
                .setComponent(startRunEvent.getComponent())
                .setEventContentFromJsonString(Json.toJsonString(metadata))
                .setRunTag(startRunEvent.getComponent() + RUN_POSTFIX)
                .setRunId(startRunEvent.getRunId())
                .setType(CLOSE_RUN)
                .setStatus(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .setStartTimestamp(startRunEvent.getStartTimestamp())
                .setEndTimestamp(LocalDateTime.now(clock))
                .setTokens(tokens)
                .build();
    }


    public Event getCloseRunEvent(final Event startRunEvent,
                                  final String content,
                                  final boolean success,
                                  final Map<String, String> tokens) {
        return eventFromWorkflowAware(startRunEvent)
                .setCategory(SYSTEM)
                .setComponent(startRunEvent.getComponent())
                .setRunTag(startRunEvent.getComponent() + RUN_POSTFIX)
                .setRunId(startRunEvent.getRunId())
                .setType(CLOSE_RUN)
                .setStatus(success ? STATUS_SUCCESS : STATUS_FAILURE)
                .setEventContentFromJsonString(content)
                .setStartTimestamp(startRunEvent.getStartTimestamp())
                .setEndTimestamp(LocalDateTime.now(clock))
                .setTokens(tokens)
                .build();
    }


    private Event.Builder eventFromWorkflowAware(final WorkflowAware workflowAware) {
        return new Event.Builder(
                workflowAware.getWorkflowId(),
                workflowAware.getParentWorkflowId(),
                workflowAware.getRootWorkflowId(),
                UUID.randomUUID().toString(),
                LocalDateTime.now(clock));
    }
}
