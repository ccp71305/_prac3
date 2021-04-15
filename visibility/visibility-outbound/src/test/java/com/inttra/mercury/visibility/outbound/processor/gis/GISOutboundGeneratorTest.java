package com.inttra.mercury.visibility.outbound.processor.gis;

import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEvent;
import com.inttra.mercury.visibility.common.model.containerEvent.ContainerEventOutbound;
import com.inttra.mercury.visibility.common.persistence.ContainerEventDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundDao;
import com.inttra.mercury.visibility.common.service.S3WorkspaceService;
import com.inttra.mercury.visibility.outbound.TestUtil;
import com.inttra.mercury.visibility.outbound.processor.model.OutboundTransactionResults;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class GISOutboundGeneratorTest {
    @Mocked
    private ContainerEventOutboundDao containerEventOutboundDao;
    @Mocked
    private ContainerEventDao containerEventDao;
    @Mocked
    private GISTransaction gisTransaction;
    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    private GISOutboundGenerator gisOutboundGenerator;

    @Before
    public void setup() {
        gisOutboundGenerator = new GISOutboundGenerator(
                containerEventOutboundDao,
                containerEventDao,
                gisTransaction,
                s3WorkspaceService
        );
    }

    @Test
    public void validOutput(@Capturing Logger logger) {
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
        new Expectations() {{
            containerEventOutboundDao.getUnprocessedTransactions(ipfId, lastTransactionCreateDate);
            result = containerEventOutboundList;
            containerEventDao.findById(anyString);
            result = containerEvents;
            gisTransaction.build((ContainerEventOutbound) any, (ContainerEvent) any);
            result = gisTransactionResult;
            s3WorkspaceService.putObject(anyString, anyString, anyString);
        }};
        OutboundTransactionResults result = gisOutboundGenerator.createAndSendTransactions(ipfId, batchSize, lastTransactionCreateDate);
        new Verifications() {{
            logger.debug("Generated {} files ", 3);
        }};
        assertEquals(5, result.getProcessedTransactionCount());
    }
}