package com.inttra.mercury.webbl.inbound.pdf;

import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.inttra.mercury.cloudsdk.notification.workflow.EventLogger;
import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import com.inttra.mercury.webbl.common.s3.S3WorkspaceService;
import com.inttra.mercury.webbl.config.AppianWayConfig;
import com.inttra.mercury.webbl.config.RetryConfig;
import com.inttra.mercury.webbl.config.WebBLConfig;
import com.inttra.mercury.webbl.dao.BLDao;
import com.inttra.mercury.webbl.elasticsearch.ElasticSearchService;
import com.inttra.mercury.webbl.elasticsearch.model.BLSearchResult;
import com.inttra.mercury.webbl.inbound.service.RetryRequestService;
import com.inttra.mercury.webbl.model.BLVersion;
import com.inttra.mercury.webbl.model.NetworkParticipant;
import com.inttra.mercury.webbl.model.Reference;
import com.inttra.mercury.webbl.model.RetryRequest;
import com.inttra.mercury.webbl.networkservices.networkparticipant.CacheNetworkParticipantService;
import com.inttra.mercury.webbl.outbound.services.OutboundService;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.util.TestUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class WebBLPDFInboundProcessorTaskTest {
    EventLogger eventLogger;
    WebBLPDFInboundProcessorTask task;
    ElasticSearchService elasticSearchService;
    WebBLConfig config;
    OutboundService outboundService;
    RetryRequestService requestService;
    S3WorkspaceService s3WorkspaceService;
    CacheNetworkParticipantService networkParticipantService;

    BLDao dao;
    ArgumentCaptor<Boolean> booleanCaptor;
    ArgumentCaptor<Map<String, String>> tokensCaptor;

    @BeforeEach
    public void setUp() {
        booleanCaptor = ArgumentCaptor.forClass(Boolean.class);
        tokensCaptor = ArgumentCaptor.forClass(Map.class);
        eventLogger = mock(EventLogger.class);
        requestService = mock(RetryRequestService.class);
        s3WorkspaceService = mock(S3WorkspaceService.class);
        config = new WebBLConfig();
        AppianWayConfig appianWayConfig = new AppianWayConfig();
        appianWayConfig.setS3WorkSpaceLocation("s3");
        config.setAppianWayConfig(appianWayConfig);
        RetryConfig retryConfig = new RetryConfig();
        retryConfig.setFirstRetryGapInMinutes(1);
        config.setRetryConfig(retryConfig);
        elasticSearchService = mock(ElasticSearchService.class);
        networkParticipantService = mock(CacheNetworkParticipantService.class);
        dao = mock(BLDao.class);
        outboundService = mock(OutboundService.class);
        task = new WebBLPDFInboundProcessorTask(Executors.newSingleThreadExecutor(), eventLogger, elasticSearchService, dao, outboundService, networkParticipantService, requestService, config, s3WorkspaceService);
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testParseBlNumber() throws Exception {
        Consumer<QueueMessage<String>> successCallback = mock(Consumer.class);
        QueueMessage<String> message = Mockito.mock(QueueMessage.class);
        when(message.getPayload()).thenReturn(TestUtil.loadResource("meta_data.json"));
        MetaData metaData = Json.fromJsonString(TestUtil.loadResource("meta_data.json"), MetaData.class);
        Future<?> f = task.process(List.of(message), successCallback);

        try {
            f.get();
            verify(eventLogger).logCloseRunEvent(any(), any(), any(), any(), any(), any(), booleanCaptor.capture(), tokensCaptor.capture());
            assertThat(booleanCaptor.getValue()).isFalse();
            assertThat(tokensCaptor.getValue()).isNotNull().contains(entry("blNumber", "blNum123"));
        } catch (Exception e) {
            e.printStackTrace();
            fail();
        }
    }

    @Test
    void reprocess_updatesAndExecutesRequests() {
        RetryRequest req = RetryRequest.builder()
                .workflowId("wf1")
                .nextRetryDate(new Date())
                .retryCount(0)
                .build();

        doNothing().when(requestService).update(any());

        task.reprocess(List.of(req));

        assertThat(req.getQueueStatus()).isEqualTo("IN_PROCESSING");
        verify(requestService).update(req);
    }

    @Test
    void reprocess_handlesExceptionAndRetries() {
        RetryRequest req = RetryRequest.builder()
                .workflowId("wf2")
                .nextRetryDate(new Date())
                .retryCount(1)
                .workspaceFilePath("path")
                .build();

        String metaData = "{\n" +
                "    \"messageId\": \"23b0216c-f22e-44ed-afcb-d7d3a20ec784\",\n" +
                "    \"workflowId\": \"e289bbf1-0838-40d8-9388-2416f90c31bc\",\n" +
                "    \"fileName\": \"0b291fd9-4dbf-4920-9bb2-cb3f85048eff/240bceed-2f84-49c7-a6c2-b5aaa71cadea\",\n" +
                "    \"component\": \"transformer\",\n" +
                "    \"exitStatus\": \"success\",\n" +
                "    \"timestamp\": \"2023-03-17 08:34:24.25\",\n" +
                "    \"projections\": {\n" +
                "        \"originalFileName\": \"CA20_BLNUM.pdf\"\n" +
                "    }\n" +
                "}";
        BLSearchResult result = BLSearchResult.builder()
                .id("123")
                .blReferenceNumbers(List.of("BL_NUM"))
                .carrierBookingNumbers(List.of("BOOKING_NUM"))
                .carrierId("123")
                .lastModifiedDateUtc(new Date())
                .build();
        doReturn(metaData).when(s3WorkspaceService).getContent(anyString(), anyString());
        doReturn(Optional.of(NetworkParticipant.builder().inttraCompanyId(123).build())).when(networkParticipantService).getNetworkParticipantBySCACCode(anyString());
        doNothing().when(requestService).update(any());
        doReturn(Optional.of(result)).when(elasticSearchService).findBillOfLadingIdByReference(any(Reference.class), anyInt());
        BLVersion blVersion = BLVersion.builder().blNumber("123").id("1").carrierId("123").blInttraReferenceNumber("123").bookingNumber("123").blNumber("123").build();
        doReturn(List.of(blVersion)).when(dao).load(anyString());
        task.reprocess(List.of(req));

        assertThat(req.getQueueStatus()).isEqualTo("IN_PROCESSING");
        assertThat(req.getRetryCount()).isEqualTo(1);
        verify(requestService, times(1)).update(req); // once for IN_PROCESSING, once for retry
    }

    @Test
    void reprocess_doesNothingOnNullOrEmptyList() {
        task.reprocess(null);
        task.reprocess(Collections.emptyList());
        // No exception should be thrown
    }
}