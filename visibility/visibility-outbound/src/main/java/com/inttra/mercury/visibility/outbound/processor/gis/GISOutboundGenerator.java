package com.inttra.mercury.visibility.outbound.processor.gis;

import com.amazonaws.services.sqs.model.Message;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.processor.ProcessingConstants;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.processor.OutboundSqsProcessor;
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
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    //TODO: May need to identify individual transactions rather than using date range
    public OutboundTransactionResults createAndSendBatchTransactions(Integer ipfId, Integer batchSize, Date lastTransactionCreateDate) {
        String ipf = String.valueOf(ipfId);
        List<ContainerEventOutbound> containerEventOutboundList = containerEventOutboundDao.getUnprocessedTransactions(ipfId, lastTransactionCreateDate);
        int transactionCount = containerEventOutboundList.size();
        log.info("Searching for IPF ID {} with date {}, found {} transactions to be sent in outbound", ipfId, lastTransactionCreateDate, transactionCount);
        if (transactionCount > 0) {
            String rootWorkflowId = randomGenerator.randomUUID();
            Map<String, String> projections = new HashMap<>();
            projections.put(ProcessingConstants.OUTBOUND_TRANSACTION_COUNT, String.valueOf(transactionCount));
            projections.put(ProcessingConstants.INTEGRATION_PROFILE_FORMAT_ID, ipf);
            MetaData batchMetaData = new MetaData.Builder(
                    rootWorkflowId,
                    rootWorkflowId,
                    rootWorkflowId,
                    null,
                    null,
                    OutboundSqsProcessor.COMPONENT,
                    LocalDateTime.now(Clock.systemUTC()))
                    .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
                    .setProjections(projections)
                    .build();

            splitListPerBatchSize(containerEventOutboundList, batchSize)
                    .forEach(listOfContainerEventOutbound -> createAndSendBatchTransactions(listOfContainerEventOutbound, ipf, batchMetaData));
            return OutboundTransactionResults.builder()
                    .processedTransactionCount(transactionCount)
                    .lastTransactionCreateTimestamp(getDateFromContainerEventOutboundSequence(containerEventOutboundList.get(transactionCount - 1)))
                    .build();
        } else {
            log.warn("Did not find any transactions for IPF ID {}", ipfId);
            return null;
        }
    }

    private <T> Stream<List<T>> splitListPerBatchSize(List<T> inputList, int batchSize) {
        AtomicInteger counter = new AtomicInteger();
        return inputList.stream()
                .collect(Collectors.groupingBy(it -> counter.getAndIncrement() / batchSize))
                .values()
                .stream();
    }

    private void createAndSendBatchTransactions(List<ContainerEventOutbound> containerEventOutboundList, String ipfId) {
        try {
            String s3FileName = createS3FileName(ipfId);
            String rootWorkflowId = randomGenerator.randomUUID();
            String fileContents = containerEventOutboundList
                    .stream()
                    .map(containerEventOutbound -> generateTransaction(containerEventOutbound, rootWorkflowId, s3FileName))
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining("\n"));
            persistToS3(fileContents, s3FileName);
        } catch (Exception e) {
            log.error("Could not create batch file for IPF ID: {}", ipfId, e);
        }
    }

    private String generateTransaction(ContainerEventOutbound containerEventOutbound,
                                       String rootWorkflowId,
                                       String s3FileName) {
        MetaData metaData = createMetaData(rootWorkflowId);
        String gisData = null;
        ContainerEvent containerEvent = null;
        try {
            if (containerEventOutbound.getGisOutboundDetails() == null) {
                containerEventOutbound.setGisOutboundDetails(new GISOutboundDetails());
            }

            containerEvent = getInboundContainerEvent(containerEventOutbound.getInboundContainerEventId());
            gisData = gisTransaction.build(containerEventOutbound, containerEvent);
            if (gisData != null) {
                logEvent(metaData, null, containerEventOutbound, containerEvent, true, null, s3FileName);
            } else {
                logEvent(metaData, null, containerEventOutbound, containerEvent, true, null, IGNORED_OUTPUT_FILENAME);
            }
        } catch (Exception e) {
            log.error("Failed to generate outbound message for Outbound DDB - IPF ID: {}, Sort Key {}", containerEventOutbound.getIntegrationProfileFormatId(), containerEventOutbound.getSortKey(), e);
            logEvent(metaData, null, containerEventOutbound, containerEvent, false, e, FAILED_OUTPUT_FILENAME);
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

    public void createAndSendSingleTransaction(ContainerEventOutbound containerEventOutbound, MetaData metaData) {
        String s3FileName = createS3FileName(containerEventOutbound.getIntegrationProfileFormatId());
        String fileContent = generateTransaction(containerEventOutbound, metaData.getRootWorkflowId(), s3FileName);
        persistToS3(fileContent, s3FileName);
    }

    private Date getDateFromContainerEventOutboundSequence(ContainerEventOutbound containerEventOutbound) {
        String timeInMs = containerEventOutbound.getSequenceNumber().split("_")[0];
        long dateInMillis = Long.parseLong(timeInMs);
        return new Date(dateInMillis);
    }

    private String createS3FileName(String ipfId) {
        IntegrationProfileFormat ipf = integrationProfileFormatService.getIntegrationProfileFormat(String.valueOf(ipfId));
        if (ipf == null) {
            throw new IllegalArgumentException(String.format("Could not find IntegrationProfileFormat: %s", ipfId));
        }
        UUID uuid = UUID.randomUUID();
        return s3KeyPrefix +
                ipf.getReceiverEdiId() + "_" +
                ipf.getFormat()  + "_" +
                Math.abs(uuid.getMostSignificantBits()) + "_" +
                Math.abs(uuid.getLeastSignificantBits()) + ".txt";
    }

    private MetaData createMetaData(String rootWorkflowId) {
        String workflowId = randomGenerator.randomUUID();
        return new MetaData.Builder(
                rootWorkflowId,
                rootWorkflowId,
                workflowId,
                null,
                null,
                OutboundSqsProcessor.COMPONENT,
                LocalDateTime.now(Clock.systemUTC()))
                .setExitStatus(MetaData.EXIT_STATUS_SUCCESS)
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
        eventLogger.logEvent(metaData, content, OutboundSqsProcessor.COMPONENT, status, tokens, failure);
    }

}
