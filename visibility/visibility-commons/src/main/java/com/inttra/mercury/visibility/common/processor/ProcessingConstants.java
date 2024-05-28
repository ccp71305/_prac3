package com.inttra.mercury.visibility.common.processor;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventSubmission;
import com.inttra.mercury.visibility.common.model.containerEvent.Reference;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class ProcessingConstants {
    // Event Tracking Projection Attributes
    public static final String SCAC = "scac";
    public static final String CARRIER_BK_REF = "carrierBookingReference";
    public static final String BILL_OF_LADING_REF = "billOfLadingReferences";
    public static final String STATUS_EVENT_CODE =  "statusEventCode";
    public static final String STATUS_EVENT_DATE =  "statusEventDate";
    public static final String STATUS_EVENT_LOCATION =  "statusEventLocation";
    public static final String CE_DYNAMO_ID = "containerEventId";
    public static final String CE_OUT_IPF = "containerEventOutboundIPFId";
    public static final String CE_OUT_SORT = "containerEventOutboundSortKey";
    public static final String CE_OUT_CREATE_DATE_UTC = "containerEventOutboundCreateDate";
    public static final String CE_OUT_OUTBOUND_CUSTOMER = "containerEventOutboundCustomer";
    public static final String CE_OUT_OUTBOUND_EDI_ID = "containerEventOutboundEdiId";
    public static final String CE_OUT_DELIVERY = "containerEventOutboundDelivery";
    public static final String MATCH_RESULT = "foundMatchingTransactions";
    public static final String PENDING_START_TIME = "pendingStartTime";
    public static final String ATTEMPTS = "attempts";
    public static final String CONTAINER_EVENT_OUTBOUND_OBJECT = "ceOutboundObject";
    public static final String EDI_ID = "ediId";
    public static final String INTEGRATION_PROFILE_FORMAT_ID = "integrationProfileFormatId";
    public static final String EQUIPMENT_IDENTIFIER = "equipmentIdentifier";
    public static final String SUBSCRIPTION_KEY = "subscriptionHashKey";
    public static final String CE_OUT_FILE = "containerEventOutboundS3FileName";
    public static final String CE_OUT_BUCKET = "containerEventOutboundS3Bucket";
    public static final String OUTBOUND_TRANSACTION_COUNT = "outboundTransactionCount";
    public static final String TRANSACTIONS_PER_FILE = "transactionsPerFile";
    public static final String TIME_LIMIT_IN_MINUTES = "timeLimitInMinutes";
    public static final String REPORT_CONTEXT = "errorReport";
    public static final String EMAIL_STATUS = "emailStatus";
    public static final String EMAIL_DATE = "emailDate";
    public static final String GPS_EVENT_CODE = "CI";
    public static final String DEFAULT_DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss.SS";
    public static final DateTimeFormatter UTC_DATETIME_FORMATTER = DateTimeFormatter.ofPattern(DEFAULT_DATE_TIME_PATTERN).withZone(ZoneId.of("UTC"));

    public static Map<String, String> buildContainerEventTokens(ContainerEvent containerEvent) {
        Map<String, String> tokens = new HashMap<>();
        if (containerEvent != null) {
            tokens.put(CE_DYNAMO_ID, containerEvent.getHashKey());
            tokens.putAll(buildContainerEventSubmissionTokens(containerEvent.getContainerEventSubmission()));

            //Override input with resolved values
            if (containerEvent.getEnrichedProperties() != null) {
                if (containerEvent.getEnrichedProperties().getCarrierNetworkParticipant() != null) {
                    tokens.put(SCAC, containerEvent.getEnrichedProperties().getCarrierNetworkParticipant().getScacCode());
                }
                if (containerEvent.getEnrichedProperties().getEventLocationGeography() != null) {
                    tokens.put(STATUS_EVENT_LOCATION, containerEvent.getEnrichedProperties().getEventLocationGeography().getUnLocode());
                }
            }
        }
        return tokens;
    }

    public static Map<String, String> buildContainerEventSubmissionTokens(ContainerEventSubmission containerEventSubmission) {
        Map<String, String> tokens = new HashMap<>();
        if (containerEventSubmission != null) {
            tokens.put(SCAC, containerEventSubmission.getCarrierScac());
            if (containerEventSubmission.getReferences() != null) {
                tokens.put(CARRIER_BK_REF, containerEventSubmission.getReferences()
                        .stream()
                        .filter(reference -> {
                            return ReferenceType.CarrierBookingReference == reference.getReferenceType();
                        })
                        .map(Reference::getReferenceValue)
                        .collect(Collectors.joining(",")));
                tokens.put(BILL_OF_LADING_REF, containerEventSubmission.getReferences()
                        .stream()
                        .filter(reference -> {
                            return ReferenceType.BillOfLadingNumber == reference.getReferenceType();
                        })
                        .map(Reference::getReferenceValue)
                        .collect(Collectors.joining(",")));
            }
            tokens.put(STATUS_EVENT_CODE, containerEventSubmission.getEventTypeCode());
            if (containerEventSubmission.getEventDateTime() != null) {
                tokens.put(STATUS_EVENT_DATE, containerEventSubmission.getEventDateTime().getDateValue());
            }
            if (containerEventSubmission.getEventLocation() != null) {
                tokens.put(STATUS_EVENT_LOCATION, containerEventSubmission.getEventLocation().getIdentifierValue());
            }
            if (containerEventSubmission.getEquipmentDetails() != null) {
                tokens.put(EQUIPMENT_IDENTIFIER, containerEventSubmission.getEquipmentDetails().getEquipmentReference());
            }
        }
        return tokens;
    }

    public static Map<String, String> buildContainerEventOutboundTokens(ContainerEventOutbound containerEventOutbound) {
        Map<String, String> tokens = new HashMap<>();
        if (containerEventOutbound != null) {
            tokens.put(CE_OUT_IPF, containerEventOutbound.getHashKey());
            tokens.put(CE_OUT_SORT, containerEventOutbound.getSortKey());
            tokens.put(CE_OUT_CREATE_DATE_UTC, UTC_DATETIME_FORMATTER.format(Instant.ofEpochMilli(Long.parseLong(containerEventOutbound.getSortKey().split("_")[0]))));
            tokens.put(CE_DYNAMO_ID, containerEventOutbound.getInboundContainerEventId());
            if (containerEventOutbound.getSubscription() != null) {
                tokens.put(SUBSCRIPTION_KEY, String.valueOf(containerEventOutbound.getSubscription().getHashKey()));
                tokens.put(CE_OUT_OUTBOUND_CUSTOMER, String.valueOf(containerEventOutbound.getSubscription().getInttraCompanyId()));
            }
            if (containerEventOutbound.getGisOutboundDetails() != null) {
                tokens.put(CE_OUT_OUTBOUND_EDI_ID, containerEventOutbound.getGisOutboundDetails().getReceiverEDIId());
            }
        }
        return tokens;
    }
}
