package com.inttra.mercury.visibility.outbound.processor.gis;

import com.amazonaws.services.sqs.model.Message;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutboundMetaData;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.model.containerEvent.MatchedBooking;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ContainerEventPreferences;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.processor.OutboundSingleTransactionProcessor;
import com.inttra.mercury.visibility.outbound.processor.model.OutboundTransactionResults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Slf4j
public class GISOutboundGenerator {
    private static final int RANDOM_ID_LENGTH = 10;
    private static final String IGNORED_OUTPUT_FILENAME = "IGNORED - no outbound generated";
    private static final String FAILED_OUTPUT_FILENAME = "FAILED - no outbound generated";
    private final ContainerEventOutboundDao containerEventOutboundDao;
    private final ContainerEventDao containerEventDao;
    private final GISTransaction gisTransaction;
    private final S3WorkspaceService s3WorkspaceService;
    private final OutboundProcessorConfig config;
    private final String s3KeyPrefix;
    private final EventLogHandler eventLogger;
    private final RandomGenerator randomGenerator;

    @Inject
    public GISOutboundGenerator(ContainerEventOutboundDao containerEventOutboundDao,
                                ContainerEventDao containerEventDao,
                                GISTransaction gisTransaction,
                                S3WorkspaceService s3WorkspaceService,
                                OutboundProcessorConfig config,
                                EventLogHandler eventLogger,
                                RandomGenerator randomGenerator) {
        this.containerEventOutboundDao = containerEventOutboundDao;
        this.containerEventDao = containerEventDao;
        this.gisTransaction = gisTransaction;
        this.s3WorkspaceService = s3WorkspaceService;
        this.config = config;
        this.s3KeyPrefix = appendSlash(this.config.getOutboundS3path());
        this.eventLogger = eventLogger;
        this.randomGenerator = randomGenerator;
    }

    public void createAndSendSingleTransaction(ContainerEventOutboundMetaData containerEventOutbound, Message sqsMessage) {
        if (!excludeTransaction(containerEventOutbound.getOutboundEvent(), containerEventOutbound.getInboundEvent())) {
            createAndSendTransactions(List.of(containerEventOutbound), sqsMessage.getBody());
        }
    }

    public OutboundTransactionResults createAndSendBatchTransactions(Integer ipfId, Integer batchSize, Date lastTransactionCreateDate) {
        List<ContainerEventOutbound> containerEventOutboundList = containerEventOutboundDao.getUnprocessedTransactions(ipfId, lastTransactionCreateDate);
        int transactionCount = containerEventOutboundList.size();
        log.debug("Searching for IPF ID {} with date {} ({}), found {} transactions to be sent in outbound",
                ipfId,
                lastTransactionCreateDate,
                lastTransactionCreateDate.getTime(),
                transactionCount);
        if (transactionCount > 0) {
            List<ContainerEventOutboundMetaData> qualifiedEvents = containerEventOutboundList.stream()
                    .map(item -> ContainerEventOutboundMetaData.builder().outboundEvent(item).inboundEvent(getInboundContainerEvent(item.getInboundContainerEventId())).build())
                    .filter(item -> !excludeTransaction(item.getOutboundEvent(), item.getInboundEvent()))
                    .toList();
            List<List<ContainerEventOutboundMetaData>> containerEventOutboundBatches = Lists.partition(qualifiedEvents, batchSize);
            // throw error when any batch fails
            for (List<ContainerEventOutboundMetaData> listOfContainerEventOutbound : containerEventOutboundBatches) {
                createAndSendTransactions(listOfContainerEventOutbound, null);
            }
            return OutboundTransactionResults.builder()
                    .processedTransactionCount(transactionCount)
                    .lastTransactionCreateTimestamp(getDateFromContainerEventOutboundSequence(containerEventOutboundList.get(transactionCount - 1)))
                    .build();
        } else {
            return OutboundTransactionResults.builder()
                    .processedTransactionCount(0)
                    .lastTransactionCreateTimestamp(lastTransactionCreateDate)
                    .build();
        }
    }

    private void createAndSendTransactions(List<ContainerEventOutboundMetaData> containerEventOutboundList,
                                           String eventLogContent) {
        AtomicReference<String> s3FileName = new AtomicReference<>();
        s3FileName.set(createS3FileName(containerEventOutboundList.get(0).getOutboundEvent().getGisOutboundDetails()));
        String fileContents = containerEventOutboundList
                .stream()
                .map(containerEventOutbound -> generateTransaction(containerEventOutbound, s3FileName.get(), eventLogContent))
                .filter(Objects::nonNull)
                .collect(Collectors.joining("\n"));
        persistToS3(fileContents, s3FileName.get());
    }

    private String generateTransaction(ContainerEventOutboundMetaData containerEventOutboundMetaData,
                                       String s3FileName,
                                       String eventLogContent) {
        MetaData transactionMetaData = null;
        String gisData = null;
        ContainerEvent containerEvent = containerEventOutboundMetaData.getInboundEvent();
        ContainerEventOutbound containerEventOutbound = containerEventOutboundMetaData.getOutboundEvent();
        try {
            transactionMetaData = createTransactionMetaData(containerEvent);
            gisData = gisTransaction.build(containerEventOutbound, containerEvent);
            if (gisData != null) {
                logEvent(transactionMetaData, eventLogContent, containerEventOutbound, containerEvent, true, null, s3FileName);
            } else {
                logEvent(transactionMetaData, eventLogContent, containerEventOutbound, containerEvent, true, null, IGNORED_OUTPUT_FILENAME);
            }
        } catch (Exception e) {
            log.error("Failed to generate outbound message for Outbound DDB - IPF ID: {}, Sort Key {}", containerEventOutbound.getIntegrationProfileFormatId(), containerEventOutbound.getSortKey(), e);
            logEvent(transactionMetaData, eventLogContent, containerEventOutbound, containerEvent, false, e, FAILED_OUTPUT_FILENAME);
        }
        return gisData;
    }

    private ContainerEvent getInboundContainerEvent(String inboundContainerEventId) {
        List<ContainerEvent> containerEvents = containerEventDao.findById(inboundContainerEventId);
        if (containerEvents == null || containerEvents.isEmpty()) {
            throw new IllegalArgumentException(String.format("Could not find inbound transaction with ID %s", inboundContainerEventId));
        }
        return containerEvents.get(0);
    }

    private void persistToS3(String fileContents, String s3FileName) {
        if (!Strings.isNullOrEmpty(fileContents)) {
            log.debug("Writing to S3: {}/{}", config.getOutboundS3Bucket(), s3FileName);
            s3WorkspaceService.putObject(config.getOutboundS3Bucket(), s3FileName, fileContents);
        }
    }

    private String appendSlash(String input) {
        return (input.endsWith("/"))
                ? input
                : input + "/";
    }

    private Date getDateFromContainerEventOutboundSequence(ContainerEventOutbound containerEventOutbound) {
        String timeInMs = containerEventOutbound.getSequenceNumber().split("_")[0];
        long dateInMillis = Long.parseLong(timeInMs);
        return new Date(dateInMillis);
    }

    private String createS3FileName(GISOutboundDetails gisOutboundDetails) {
        if (gisOutboundDetails == null) {
            throw new IllegalArgumentException("Missing GIS Outbound Details");
        }
        return s3KeyPrefix +
                gisOutboundDetails.getReceiverEDIId() + "_" +
                gisOutboundDetails.getOutboundFormat().getFormat() + "_" +
                Instant.now(Clock.systemUTC()).toEpochMilli() + "_" +
                RandomStringUtils.randomNumeric(RANDOM_ID_LENGTH) + ".txt";
    }

    private MetaData createTransactionMetaData(ContainerEvent containerEvent) {
        String rootWorkflowId = null;
        String parentWorkflowId = null;
        String workflowId = null;
        String bucket = null;
        String fileName = null;
        Map<String, String> projections = new HashMap<>();
        if (containerEvent != null && containerEvent.getMetaData() != null) {
            rootWorkflowId = containerEvent.getMetaData().getRootWorkflowId();
            parentWorkflowId = containerEvent.getMetaData().getParentWorkflowId();
            workflowId = containerEvent.getMetaData().getWorkflowId();
            bucket = containerEvent.getMetaData().getBucket();
            fileName = containerEvent.getMetaData().getFileName();
            projections.putAll(containerEvent.getMetaData().getProjections());
        } else {
            rootWorkflowId = randomGenerator.randomUUID();
            parentWorkflowId = rootWorkflowId;
            workflowId = rootWorkflowId;
        }
        return new MetaData.Builder(
                workflowId,
                parentWorkflowId,
                rootWorkflowId,
                bucket,
                fileName,
                OutboundSingleTransactionProcessor.COMPONENT,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();
    }

    private void logEvent(MetaData metaData,
                          String content,
                          ContainerEventOutbound containerEventOutbound,
                          ContainerEvent containerEvent,
                          boolean status,
                          Exception failure,
                          String s3FileName) {
        Map<String, String> tokens = ProcessingConstants.buildContainerEventOutboundTokens(containerEventOutbound);
        tokens.putAll(ProcessingConstants.buildContainerEventTokens(containerEvent));
        tokens.put(ProcessingConstants.CE_OUT_FILE, s3FileName);
        if (status && !IGNORED_OUTPUT_FILENAME.equals(s3FileName)) {
            tokens.put(ProcessingConstants.CE_OUT_BUCKET, config.getOutboundS3Bucket());
        }
        log.info("CE In: {} -> CE Out {}-{} sent output to {}, with status {}",
                containerEventOutbound.getInboundContainerEventId(),
                containerEventOutbound.getHashKey(),
                containerEventOutbound.getSortKey(),
                s3FileName,
                status);
        eventLogger.logEvent(metaData, content, OutboundSingleTransactionProcessor.COMPONENT, status, tokens, failure);
    }

    private boolean excludeTransaction(ContainerEventOutbound containerEventOutbound, ContainerEvent containerEventInbound) {
        boolean excludeTransaction = false;
        Map<String, String> preferences = containerEventOutbound.getSubscription().getPreferences();
        if (preferences == null || preferences.isEmpty()) {
            excludeTransaction = true;
        }

        if (null != preferences) {
            String carrierList = preferences.getOrDefault(ContainerEventPreferences.excludedCarrierList.name(), "").toUpperCase();
            if (!carrierList.endsWith(",")) {
                carrierList = carrierList + ",";
            }
            boolean excludeCarrier = carrierList.contains(containerEventInbound.getEnrichedProperties().getCarrierNetworkParticipant().getScacCode().toUpperCase() + ",");
            boolean excludeNonInttraBooking = Boolean.parseBoolean(preferences.getOrDefault(ContainerEventPreferences.sendOnlyInttraBooking.name(), "false"))
                    && containerEventInbound.getEnrichedProperties().getMatchedBookings() != null
                    && containerEventInbound.getEnrichedProperties().getMatchedBookings().stream().allMatch(MatchedBooking::isNonInttraBooking);
            excludeTransaction = excludeCarrier || excludeNonInttraBooking;
        }
        if (excludeTransaction) {
            MetaData transactionMetaData = createTransactionMetaData(containerEventInbound);
            logEvent(transactionMetaData, null, containerEventOutbound, containerEventInbound, true, null, IGNORED_OUTPUT_FILENAME);
        }

        return excludeTransaction;
    }
}
