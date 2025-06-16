package com.inttra.mercury.visibility.outbound.processor.gis;

import com.inttra.mercury.messaging.sqs.SQSClient;
import com.inttra.mercury.messaging.util.RandomGenerator;
import com.inttra.mercury.visibility.common.logging.EventLogHandler;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.outbound.TestUtil;
import com.inttra.mercury.visibility.outbound.config.OutboundProcessorConfig;
import com.inttra.mercury.visibility.outbound.processor.OutboundEnrichmentUtil;
import com.inttra.mercury.visibility.outbound.processor.model.OutboundTransactionResults;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;


@ExtendWith(MockitoExtension.class)
public class OutboundGeneratorTest {
    @Mock
    private ContainerEventOutboundDao containerEventOutboundDao;
    @Mock
    private ContainerEventDao containerEventDao;
    @Mock
    private GISTransaction gisTransaction;
    @Mock
    private S3WorkspaceService s3WorkspaceService;
    @Mock
    private IntegrationProfileFormatService integrationProfileFormatService;
    @Mock
    private EventLogHandler eventLogger;
    @Mock
    private RandomGenerator randomGenerator;
    @Mock
    IntegrationProfileFormatService ipfService;
    @Mock
    SQSClient sqsClient;
    @Mock
    OutboundEnrichmentUtil enrichmentUtil;

    private OutboundProcessorConfig config;
    private OutboundGenerator gisOutboundGenerator;

    @BeforeEach
    public void setup() {
        config = new OutboundProcessorConfig();
        config.setOutboundS3path("path");
        config.setOutboundS3Bucket("bucket");
        gisOutboundGenerator = new OutboundGenerator(
                containerEventOutboundDao,
                containerEventDao,
                gisTransaction,
                s3WorkspaceService,
                config,
                eventLogger,
                randomGenerator,
                ipfService,
                sqsClient,
                enrichmentUtil
        );
    }

    @Test
    public void validOutput() {
        Integer ipfId = 1;
        Integer batchSize = 2;
        Date lastTransactionCreateDate = Date.from(LocalDate.of(2021, 1, 1).atStartOfDay().toInstant(ZoneOffset.UTC));
        List<ContainerEventOutbound> containerEventOutboundList = List.of(
                TestUtil.createContainerEventOutbound(),
                TestUtil.createContainerEventOutbound(),
                TestUtil.createContainerEventOutbound(),
                TestUtil.createContainerEventOutbound(),
                TestUtil.createContainerEventOutbound()
        );
        List<ContainerEvent> containerEvents = List.of(
                TestUtil.createContainerEvent()
        );
        String gisTransactionResult = "GIS TRANSACTION";
        doReturn(containerEventOutboundList).when(containerEventOutboundDao).getUnprocessedTransactions(ipfId, lastTransactionCreateDate);
        doReturn(containerEvents).when(containerEventDao).findById(anyString());
        doReturn(gisTransactionResult).when(gisTransaction).build(any(), any());
        OutboundTransactionResults result = gisOutboundGenerator.createAndSendBatchTransactions(ipfId, batchSize, lastTransactionCreateDate);
        verify(s3WorkspaceService, times(3)).putObject(eq(config.getOutboundS3BucketGIS()), anyString(), anyString());
        assertEquals(5, result.getProcessedTransactionCount());
    }
}