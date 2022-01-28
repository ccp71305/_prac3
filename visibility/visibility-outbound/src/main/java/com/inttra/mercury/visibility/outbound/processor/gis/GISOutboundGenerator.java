package com.inttra.mercury.visibility.outbound.processor.gis;

import com.amazonaws.services.sqs.model.Message;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.processor.OutboundSingleTransactionProcessor;
import com.inttra.mercury.visibility.outbound.processor.model.OutboundTransactionResults;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Slf4j
public class GISOutboundGenerator {
    private static final String IGNORED_OUTPUT_FILENAME = "IGNORED - no outbound generated";
    private static final String FAILED_OUTPUT_FILENAME = "FAILED - no outbound generated";
    private final ContainerEventOutboundDao containerEventOutboundDao;
    private final ContainerEventDao containerEventDao;
    private final GISTransaction gisTransaction;
    private final S3WorkspaceService s3WorkspaceService;
    private final OutboundProcessorConfig config;
    private final String s3KeyPrefix;
    private final IntegrationProfileFormatService integrationProfileFormatService;
    private final EventLogHandler eventLogger;
    private final RandomGenerator randomGenerator;

    @Inject
    public GISOutboundGenerator(ContainerEventOutboundDao containerEventOutboundDao,
                                ContainerEventDao containerEventDao,
                                GISTransaction gisTransaction,
                                S3WorkspaceService s3WorkspaceService,
                                OutboundProcessorConfig config,
                                @Named("IPFService") IntegrationProfileFormatService integrationProfileFormatService,
                                EventLogHandler eventLogger,
                                RandomGenerator randomGenerator) {
        this.containerEventOutboundDao = containerEventOutboundDao;
        this.containerEventDao = containerEventDao;
        this.gisTransaction = gisTransaction;
        this.s3WorkspaceService = s3WorkspaceService;
        this.config = config;
        this.s3KeyPrefix = appendSlash(this.config.getOutboundS3path());
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.eventLogger = eventLogger;
        this.randomGenerator = randomGenerator;
    }

    public void createAndSendSingleTransaction(ContainerEventOutbound containerEventOutbound, MetaData sqsMetaData, Message sqsMessage) {
        createAndSendBatchTransactions(List.of(containerEventOutbound), sqsMetaData, sqsMessage.getBody());
    }

    public OutboundTransactionResults createAndSendBatchTransactions(Integer ipfId, Integer batchSize, Date lastTransactionCreateDate) {
        List<ContainerEventOutbound> containerEventOutboundList = containerEventOutboundDao.getUnprocessedTransactions(ipfId, lastTransactionCreateDate);
        int transactionCount = containerEventOutboundList.size();
        log.debug("Searching for IPF ID {} with date {}, found {} transactions to be sent in outbound",
                ipfId,
                lastTransactionCreateDate,
                transactionCount);
        if (transactionCount > 0) {
            MetaData batchMetaData = createRootMetaData(transactionCount, String.valueOf(ipfId));
            List<List<ContainerEventOutbound>> containerEventOutboundBatches = Lists.partition(containerEventOutboundList, batchSize);
            containerEventOutboundBatches
                    .forEach(listOfContainerEventOutbound -> createAndSendBatchTransactions(listOfContainerEventOutbound, batchMetaData, null));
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

    private void createAndSendBatchTransactions(List<ContainerEventOutbound> containerEventOutboundList,
                                                MetaData sourceMetaData,
                                                String eventLogContent) {
        AtomicReference<String> s3FileName = new AtomicReference<>();
        try {
            s3FileName.set(createS3FileName(containerEventOutboundList.get(0).getGisOutboundDetails()));
            String fileContents = containerEventOutboundList
                    .stream()
                    .map(containerEventOutbound -> generateTransaction(containerEventOutbound, sourceMetaData, s3FileName.get(), eventLogContent))
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("\n"));
            persistToS3(fileContents, s3FileName.get());
        } catch (Exception e) {
            log.error("Failed to create contents for S3 file {}", s3FileName.get(), e);
        }
    }

    private String generateTransaction(ContainerEventOutbound containerEventOutbound,
                                       MetaData sourceMetaData,
                                       String s3FileName,
                                       String eventLogContent) {
        MetaData gisMetaData = null;
        String gisData = null;
        ContainerEvent containerEvent = null;
        try {
            containerEvent = getInboundContainerEvent(containerEventOutbound.getInboundContainerEventId());
            gisMetaData = createTransactionMetaData(containerEvent, sourceMetaData);
            gisData = gisTransaction.build(containerEventOutbound, containerEvent);
            if (gisData != null) {
                logEvent(gisMetaData, eventLogContent, containerEventOutbound, containerEvent, true, null, s3FileName);
            } else {
                logEvent(gisMetaData, eventLogContent, containerEventOutbound, containerEvent, true, null, IGNORED_OUTPUT_FILENAME);
            }
        } catch (Exception e) {
            log.error("Failed to generate outbound message for Outbound DDB - IPF ID: {}, Sort Key {}", containerEventOutbound.getIntegrationProfileFormatId(), containerEventOutbound.getSortKey(), e);
            if (gisMetaData == null) {
                createTransactionMetaData(containerEvent, sourceMetaData);
            }
            logEvent(gisMetaData, eventLogContent, containerEventOutbound, containerEvent, false, e, FAILED_OUTPUT_FILENAME);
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
        UUID uuid = UUID.randomUUID();
        return s3KeyPrefix +
                gisOutboundDetails.getReceiverEDIId() + "_" +
                gisOutboundDetails.getOutboundFormat().getFormat()  + "_" +
                Math.abs(uuid.getMostSignificantBits()) + "_" +
                Math.abs(uuid.getLeastSignificantBits()) + ".txt";
    }

    private MetaData createRootMetaData(int transactionCount, String ipfId) {
        String rootWorkflowId = randomGenerator.randomUUID();
        Map<String, String> projections = new HashMap<>();
        projections.put(ProcessingConstants.OUTBOUND_TRANSACTION_COUNT, String.valueOf(transactionCount));
        projections.put(ProcessingConstants.INTEGRATION_PROFILE_FORMAT_ID, ipfId);
        return new MetaData.Builder(
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                null,
                null,
                OutboundSingleTransactionProcessor.COMPONENT,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                .setProjections(projections)
                .build();
    }

    private MetaData createTransactionMetaData(ContainerEvent containerEvent, MetaData sourceMetaData) {
        String rootWorkflowId = sourceMetaData.getRootWorkflowId();
        Map<String, String> projections = new HashMap<>(sourceMetaData.getProjections());
        String workflowId = null;
        String parentWorkflowId = null;
        if (containerEvent != null && containerEvent.getMetaData() != null) {
            workflowId = containerEvent.getMetaData().getWorkflowId();
            parentWorkflowId = containerEvent.getMetaData().getRootWorkflowId();
            projections.putAll(containerEvent.getMetaData().getProjections());
        } else {
            workflowId = sourceMetaData.getWorkflowId();
            parentWorkflowId = sourceMetaData.getParentWorkflowId();
        }

        return new MetaData.Builder(
                workflowId,
                parentWorkflowId,
                rootWorkflowId,
                sourceMetaData.getBucket(),
                sourceMetaData.getFileName(),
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
        Map<String, String> tokens =  ProcessingConstants.buildContainerEventOutboundTokens(containerEventOutbound);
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

}
