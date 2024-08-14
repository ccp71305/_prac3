package com.inttra.mercury.webbl.inbound.pdf;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.logging.EventLogger;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.webbl.config.RetryConfig;
import com.inttra.mercury.webbl.config.WebBLConfig;
import com.inttra.mercury.webbl.dao.BLDao;
import com.inttra.mercury.webbl.elasticsearch.ElasticSearchService;
import com.inttra.mercury.webbl.networkservices.networkparticipant.CacheNetworkParticipantService;
import com.inttra.mercury.webbl.outbound.services.OutboundService;
import com.inttra.mercury.webbl.util.Json;
import com.inttra.mercury.webbl.util.TestUtil;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.AssertJUnit.fail;

public class WebBLPDFInboundProcessorTaskTest {
    EventLogger eventLogger;
    WebBLPDFInboundProcessorTask task;
    ElasticSearchService elasticSearchService;
    WebBLConfig config;
    OutboundService outboundService;

    CacheNetworkParticipantService networkParticipantService;

    BLDao dao;
    ArgumentCaptor<Boolean> booleanCaptor;
    ArgumentCaptor<Map<String, String>> tokensCaptor;

    @BeforeClass
    public void setUp() {
        booleanCaptor = ArgumentCaptor.forClass(Boolean.class);
        tokensCaptor = ArgumentCaptor.forClass(Map.class);
        eventLogger = mock(EventLogger.class);
        config = new WebBLConfig();
        RetryConfig retryConfig = new RetryConfig();
        retryConfig.setFirstRetryGapInMinutes(1);
        config.setRetryConfig(retryConfig);
        elasticSearchService = mock(ElasticSearchService.class);
        networkParticipantService = mock(CacheNetworkParticipantService.class);
        dao = mock(BLDao.class);
        outboundService = mock(OutboundService.class);
        task = new WebBLPDFInboundProcessorTask(Executors.newSingleThreadExecutor(), eventLogger, elasticSearchService, dao, outboundService, networkParticipantService, null, config, null);
    }

    @Test
    public void testParseBlNumber() throws Exception {
        Consumer<Message> successCallback = mock(Consumer.class);
        Message message = Mockito.mock(Message.class);
        when(message.getBody()).thenReturn(TestUtil.loadResource("meta_data.json"));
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

}