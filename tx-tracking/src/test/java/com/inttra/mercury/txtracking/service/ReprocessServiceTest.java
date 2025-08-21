package com.inttra.mercury.txtracking.service;

import com.google.gson.Gson;
import com.inttra.mercury.cloudsdk.messaging.api.MessagingClient;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.inttra.mercury.txtracking.config.ReprocessConfig;
import com.inttra.mercury.txtracking.config.TxTrackingConfig;
import com.inttra.mercury.txtracking.config.WorkspaceConfig;
import com.inttra.mercury.txtracking.model.ReprocessData;
import com.inttra.mercury.txtracking.service.elasticsearch.ContainerEventModuleSearch;
import io.searchbox.client.JestClient;
import io.searchbox.core.SearchResult;
import io.searchbox.core.Update;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class ReprocessServiceTest {
    @Mock
    private ReprocessConfig reprocessConfig;
    @Mock
    private JestClient client;
    @Mock
    private MessagingClient<String> sqsClient;
    @Mock
    private ReprocessResolver reprocessResolver;
    private ReprocessService service;
    @Mock
    S3SignatureService s3SignatureService;
    TxTrackingConfig config;

    private final String CONTENT = "{\n"+
            "      \"workflowId\": \"6f1fbd95-4fa6-446e-ad7c-7344336eed34\",\n"+
            "      \"rootWorkflowId\": \"6f1fbd95-4fa6-446e-ad7c-7344336eed34\",\n"+
            "      \"parentWorkflowId\": \"6f1fbd95-4fa6-446e-ad7c-7344336eed34\",\n"+
            "      \"bucket\": \"inttra2-qa-workspace\",\n"+
            "      \"fileName\": \"6f1fbd95-4fa6-446e-ad7c-7344336eed34/2313c7cb-3f44-4a7d-91e8-112d752c6f74\",\n"+
            "      \"component\": \"booking\",\n"+
            "      \"timestamp\": \"2020-12-18 21:08:07.16\",\n"+
            "      \"projections\": {\n"+
            "        \"fileNameToken.carrierId\": \"800103\" \n"+
            "      }\n"+
            "}";

    @Before
    public void setUp() throws  Exception{
        ReprocessData reprocessData = ReprocessData.builder().workflowId("workflowId")
                .trackingId("trackingId").content(CONTENT).queueName("queueName").build();
        WorkspaceConfig workspaceConfig = new WorkspaceConfig();
        workspaceConfig.setS3WorkSpaceBucket("bucket");
        config = new TxTrackingConfig();
        config.setWorkSpaceConfig(workspaceConfig);
        when(reprocessResolver.buildRequestForIndex(any())).thenReturn(new SearchSourceBuilder());
        when(reprocessResolver.getIndexName(any())).thenReturn("indexName");
        service = new ReprocessService(reprocessConfig, client, sqsClient, reprocessResolver, s3SignatureService, config);
    }

    @Test
    public void shouldUpdateStatusAndPutMessageInQueue() throws Exception {
        //given
        when(reprocessResolver.buildCloseRunRequest(any(), any())).thenReturn(new SearchSourceBuilder());
        ReprocessData reprocessData = ReprocessData.builder().content(CONTENT).queueName("queueName").build();
        when(reprocessResolver.buildSQSContentQueueResponse(any())).thenReturn(reprocessData);
        when(reprocessResolver.buildRequestForIndex(any())).thenReturn(new SearchSourceBuilder());
        when(reprocessResolver.getIndexName(any())).thenReturn("indexName");
        when(client.execute(any())).thenReturn(new SearchResult(new Gson()));
        //when
        service.reprocessWorkflow("workflowId", "runId");
        //then
        verify(client, times(2)).execute(any(Update.class));
        verify(sqsClient).sendMessage(any(), any());
    }

    @Test
    public void shouldThrowErrorWhenQueueNotFound() throws Exception {
        //given
        when(reprocessResolver.buildCloseRunRequest(any(), any())).thenReturn(new SearchSourceBuilder());
        ReprocessData reprocessData = ReprocessData.builder().content("content").build();
        when(reprocessResolver.buildSQSContentQueueResponse(any())).thenReturn(reprocessData);
        //then
        assertThatExceptionOfType(ReprocessException.class).isThrownBy(() ->
                service.reprocessWorkflow("workflowId", "runId"));
    }

    @Test
    public void shouldThrowErrorWhenWorkflowIdNotFound() throws Exception {
        //given
        when(reprocessResolver.buildCloseRunRequest(any(), any())).thenReturn(new SearchSourceBuilder());
        ReprocessData reprocessData = ReprocessData.builder().build();
        when(reprocessResolver.buildSQSContentQueueResponse(any())).thenReturn(reprocessData);
        //then
        assertThatExceptionOfType(ReprocessException.class).isThrownBy(() ->
                service.reprocessWorkflow("workflowId", "runId"));
    }

    @Test
    public void shouldUpdateStatusAndPutDLQMessageInQueue() throws Exception {
        //given
        QueueMessage<String> mockMsg = org.mockito.Mockito.mock(QueueMessage.class);
        when(mockMsg.getPayload()).thenReturn(CONTENT);
        when(mockMsg.getReceiptHandle()).thenReturn("receiptHandle");
        when(sqsClient.listMessages(any(), any(Integer.class), any(Integer.class)))
            .thenReturn(Collections.singletonList(mockMsg))
            .thenReturn(Collections.emptyList());
        when(client.execute(any())).thenReturn(new SearchResult(new Gson()));
        //when
        service.reprocessDLQ("queueName", null);
        //then
        verify(sqsClient, times(1)).sendMessage(any(), any());
        verify(sqsClient).deleteMessage(any(), any());
        verify(client, times(3)).execute(any());
    }

    @Test
    public void shouldStopAfterProcessingMaxTries() throws Exception {
        //given
        QueueMessage<String> mockMsg = org.mockito.Mockito.mock(QueueMessage.class);
        when(mockMsg.getPayload()).thenReturn(CONTENT);
        when(mockMsg.getReceiptHandle()).thenReturn("receiptHandle");
        when(sqsClient.listMessages(any(), any(Integer.class), any(Integer.class)))
            .thenReturn(Collections.singletonList(mockMsg));
        when(client.execute(any())).thenReturn(new SearchResult(new Gson()));
        //when
        service.reprocessDLQ("queueName", "_");
        //then
        verify(sqsClient, times(20)).listMessages(any(), any(Integer.class), any(Integer.class));
        verify(sqsClient, times(20)).deleteMessage(any(), any());
    }

    @Test
    public void shouldThrowErrorWhenDLQQueueNotFound() throws Exception {
        doThrow(new RuntimeException()).when(sqsClient).listMessages(any(), any(Integer.class), any(Integer.class));
        assertThatExceptionOfType(ReprocessException.class).isThrownBy(() ->
                service.reprocessDLQ("queueName", ""));
    }
}
