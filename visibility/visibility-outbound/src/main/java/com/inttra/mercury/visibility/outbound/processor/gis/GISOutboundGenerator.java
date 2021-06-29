package com.inttra.mercury.visibility.outbound.processor.gis;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.processor.model.OutboundTransactionResults;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public class GISOutboundGenerator {
    private final ContainerEventOutboundDao containerEventOutboundDao;
    private final ContainerEventDao containerEventDao;
    private final GISTransaction gisTransaction;
    private final S3WorkspaceService s3WorkspaceService;
    private final OutboundProcessorConfig config;
    private final String s3KeyPrefix;
    private final IntegrationProfileFormatService integrationProfileFormatService;
    private final FormatService formatService;

    @Inject
    public GISOutboundGenerator(ContainerEventOutboundDao containerEventOutboundDao,
                                ContainerEventDao containerEventDao,
                                GISTransaction gisTransaction,
                                S3WorkspaceService s3WorkspaceService,
                                OutboundProcessorConfig config,
                                @Named("IPFService") IntegrationProfileFormatService integrationProfileFormatService,
                                FormatService formatService) {
        this.containerEventOutboundDao = containerEventOutboundDao;
        this.containerEventDao = containerEventDao;
        this.gisTransaction = gisTransaction;
        this.s3WorkspaceService = s3WorkspaceService;
        this.config = config;
        this.s3KeyPrefix = appendSlash(this.config.getOutboundS3path());
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.formatService = formatService;
    }

    public OutboundTransactionResults createAndSendBatchTransactions(Integer ipfId, Integer batchSize, Date lastTransactionCreateDate) {
        List<ContainerEventOutbound> containerEventOutboundList = containerEventOutboundDao.getUnprocessedTransactions(ipfId, lastTransactionCreateDate);
        int transactionCount = containerEventOutboundList.size();
        log.debug("Searching for {} with date {}, found {} transactions to be sent in outbound", ipfId, lastTransactionCreateDate, transactionCount);
        AtomicInteger fileCount = new AtomicInteger(0);
        splitListPerBatchSize(containerEventOutboundList, batchSize)
                .map(this::createBatchFile)
                .forEach(fileContents -> {
                    fileCount.incrementAndGet();
                    persistToS3(fileContents, String.valueOf(ipfId));
                });
        log.debug("Generated {} files ", fileCount.get());
        return (fileCount.get() == 0)
                ?  OutboundTransactionResults.builder()
                        .processedTransactionCount(0)
                        .lastTransactionCreateTimestamp(lastTransactionCreateDate)
                        .build()
                : OutboundTransactionResults.builder()
                        .processedTransactionCount(transactionCount)
                        .lastTransactionCreateTimestamp(getDateFromContainerEventOutboundSequence(containerEventOutboundList.get(transactionCount-1)))
                        .build();
    }

    private <T> Stream<List<T>> splitListPerBatchSize(List<T> inputList, int batchSize) {
        AtomicInteger counter = new AtomicInteger();
        return inputList.stream()
                .collect(Collectors.groupingBy(it -> counter.getAndIncrement() / batchSize))
                .values()
                .stream();
    }

    private String createBatchFile(List<ContainerEventOutbound> containerEventOutboundList) {
        return containerEventOutboundList.stream()
                .map(this::generateTransaction)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("\n"));
    }

    private String generateTransaction(ContainerEventOutbound containerEventOutbound) {
        try {
            if (containerEventOutbound.getGisOutboundDetails() == null) {
                containerEventOutbound.setGisOutboundDetails(new GISOutboundDetails());
            }
            ContainerEvent containerEvent = getInboundContainerEvent(containerEventOutbound.getInboundContainerEventId());
            return gisTransaction.build(containerEventOutbound, containerEvent);
        } catch (Exception e) {
            log.error("Did not create outbound transaction for IPF ID: {}, Sort Key {}", containerEventOutbound.getIntegrationProfileFormatId(), containerEventOutbound.getSortKey(), e);
            return null;
        }
    }

    private ContainerEvent getInboundContainerEvent(String inboundContainerEventId) {
        List<ContainerEvent> containerEvents = containerEventDao.findById(inboundContainerEventId);
        if (containerEvents == null || containerEvents.isEmpty()) {
            throw new IllegalArgumentException(String.format("Could not find inbound transaction with ID %s", inboundContainerEventId));
        }
        return containerEvents.get(0);
    }

    private void persistToS3(String fileContents, String ipfId) {
        IntegrationProfileFormat ipf = integrationProfileFormatService.getIntegrationProfileFormat(ipfId);
        Format format = formatService.getFormat(String.valueOf(ipf.getFormatId()));
        String s3Key = s3KeyPrefix +
                ipf.getReceiverEdiId() + "_" +
                format.getFormat()  + "_" +
                Clock.systemUTC().instant().toEpochMilli()  + "_" +
                Clock.systemUTC().instant().toEpochMilli()  + ".txt";
        s3WorkspaceService.putObject(config.getOutboundS3Bucket(), s3Key, fileContents);
    }

    private String appendSlash(String input) {
        return (input.endsWith("/"))
                ? input
                : input + "/";
    }

    public void createAndSendSingleTransaction(ContainerEventOutbound containerEventOutbound) {
        String fileContent = generateTransaction(containerEventOutbound);
        persistToS3(fileContent, containerEventOutbound.getIntegrationProfileFormatId());
    }

    private Date getDateFromContainerEventOutboundSequence(ContainerEventOutbound containerEventOutbound) {
        long dateInMillis = Long.parseLong(containerEventOutbound.getSequenceNumber());
        return new Date(dateInMillis);
    }
}
