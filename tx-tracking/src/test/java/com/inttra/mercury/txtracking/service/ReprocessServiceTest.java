package com.inttra.mercury.txtracking.service;

import com.google.gson.Gson;
import com.inttra.mercury.cloudsdk.messaging.api.MessagingClient;
import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.inttra.mercury.txtracking.config.ReprocessConfig;
import com.inttra.mercury.txtracking.config.TxTrackingConfig;
import com.inttra.mercury.txtracking.config.WorkspaceConfig;
import com.inttra.mercury.txtracking.model.PurgeResponse;
import com.inttra.mercury.txtracking.model.ReprocessData;
import com.inttra.mercury.txtracking.model.ReprocessResponse;
import io.searchbox.client.JestClient;
import io.searchbox.core.SearchResult;
import io.searchbox.core.Update;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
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

    @Test
    public void downloadAndPurgeDLQReturnsEmptyWhenNoMessages() {
        when(sqsClient.listMessages(any(), any(Integer.class), any(Integer.class)))
                .thenReturn(java.util.Collections.emptyList());
        PurgeResponse response = service.downloadAndPurgeDLQ("queueEmpty");
        assertThat(response.getPreSignedUrl()).isNull();
        assertThat(response.getFileName()).isNull();
        assertThat(response.getNumberOfMessagesAffected()).isEqualTo("0");
        verify(s3SignatureService, never()).writeToS3(any(), any(), any(StringBuilder.class), any());
    }

    @Test
    public void downloadAndPurgeDLQProcessesMessagesAndDeletesThem() {
        // Setup mock messages
        QueueMessage<String> msg1 = org.mockito.Mockito.mock(QueueMessage.class);
        when(msg1.getPayload()).thenReturn("{\"workflowId\":\"wf1\"}");
        when(msg1.getReceiptHandle()).thenReturn("receipt1");

        QueueMessage<String> msg2 = org.mockito.Mockito.mock(QueueMessage.class);
        when(msg2.getPayload()).thenReturn("{\"workflowId\":\"wf2\"}");
        when(msg2.getReceiptHandle()).thenReturn("receipt2");

        when(reprocessConfig.getBaseSQSUrl()).thenReturn("https://sqs/");
        when(sqsClient.listMessages(any(), any(Integer.class), any(Integer.class)))
                .thenReturn(java.util.Arrays.asList(msg1, msg2))
                .thenReturn(java.util.Collections.emptyList());
        when(s3SignatureService.getPresignedUrl(any(), any(), any())).thenReturn("https://s3.url/file");

        PurgeResponse response = service.downloadAndPurgeDLQ("testQueue");

        // Verify messages were deleted
        verify(sqsClient, times(2)).deleteMessage(any(), any());

        // Verify S3 upload
        verify(s3SignatureService).writeToS3(any(), any(), any(StringBuilder.class), any());
        verify(s3SignatureService).getPresignedUrl(any(), any(), any());

        // Verify response
        assertThat(response.getPreSignedUrl()).isEqualTo("https://s3.url/file");
        assertThat(response.getNumberOfMessagesAffected()).isEqualTo("2");
        assertThat(response.getFileName()).isNotNull();
        assertThat(response.getFileName()).contains("testQueue_messages");
    }

    @Test
    public void downloadAndPurgeDLQProcessesMultipleBatches() {
        // Setup mock messages for multiple batches
        QueueMessage<String> msg1 = org.mockito.Mockito.mock(QueueMessage.class);
        when(msg1.getPayload()).thenReturn("message1");
        when(msg1.getReceiptHandle()).thenReturn("r1");

        QueueMessage<String> msg2 = org.mockito.Mockito.mock(QueueMessage.class);
        when(msg2.getPayload()).thenReturn("message2");
        when(msg2.getReceiptHandle()).thenReturn("r2");

        QueueMessage<String> msg3 = org.mockito.Mockito.mock(QueueMessage.class);
        when(msg3.getPayload()).thenReturn("message3");
        when(msg3.getReceiptHandle()).thenReturn("r3");

        when(reprocessConfig.getBaseSQSUrl()).thenReturn("https://sqs/");
        when(sqsClient.listMessages(any(), any(Integer.class), any(Integer.class)))
                .thenReturn(java.util.Arrays.asList(msg1, msg2))  // First batch: 2 messages
                .thenReturn(java.util.Collections.singletonList(msg3))  // Second batch: 1 message
                .thenReturn(java.util.Collections.emptyList());  // Third batch: empty
        when(s3SignatureService.getPresignedUrl(any(), any(), any())).thenReturn("https://s3.url/file");

        PurgeResponse response = service.downloadAndPurgeDLQ("multiQueue");

        // Verify all messages were deleted
        verify(sqsClient, times(3)).deleteMessage(any(), any());

        // Verify total message count
        assertThat(response.getNumberOfMessagesAffected()).isEqualTo("3");
        assertThat(response.getPreSignedUrl()).isEqualTo("https://s3.url/file");
    }

    @Test
    public void downloadAndPurgeDLQHandlesExceptionDuringProcessing() {

        when(reprocessConfig.getBaseSQSUrl()).thenReturn("https://sqs/");
        when(sqsClient.listMessages(any(), any(Integer.class), any(Integer.class)))
                .thenThrow(new RuntimeException("SQS error"));

        PurgeResponse response = service.downloadAndPurgeDLQ("errorQueue");

        // Should return empty response when exception occurs
        assertThat(response.getPreSignedUrl()).isNull();
        assertThat(response.getFileName()).isNull();
        assertThat(response.getNumberOfMessagesAffected()).isEqualTo("0");
        verify(s3SignatureService, never()).writeToS3(any(), any(), any(StringBuilder.class), any());
    }

    @Test
    public void reprocessAllDLQProcessesSingleQueue() throws Exception {
        // Setup single queue configuration
        when(reprocessConfig.getQueues()).thenReturn("queue1");
        when(reprocessConfig.getBaseSQSUrl()).thenReturn("https://sqs/");

        // Setup mock message
        QueueMessage<String> msg = org.mockito.Mockito.mock(QueueMessage.class);
        when(msg.getPayload()).thenReturn(CONTENT);
        when(msg.getReceiptHandle()).thenReturn("receipt1");

        when(sqsClient.listMessages(any(), any(Integer.class), any(Integer.class)))
                .thenReturn(Collections.singletonList(msg))
                .thenReturn(Collections.emptyList());
        when(client.execute(any())).thenReturn(new SearchResult(new Gson()));

        // Execute
        ReprocessResponse response = service.reprocessAllDLQ();

        // Verify
        assertThat(response.getTrackingId()).isNotNull();
        assertThat(response.getMessages()).isNotNull();
        assertThat(response.getMessages().size()).isEqualTo(1);
        assertThat(response.getMessages().get(0).toString()).contains("Msg count :1");
        assertThat(response.getMessages().get(0).toString()).contains("queue1");

        // Verify message was sent to pickup queue and deleted from DLQ
        verify(sqsClient, times(1)).sendMessage(any(), any());
        verify(sqsClient, times(1)).deleteMessage(any(), any());
    }

    @Test
    public void reprocessAllDLQProcessesMultipleQueues() throws Exception {
        // Setup multiple queues
        when(reprocessConfig.getQueues()).thenReturn("queue1,queue2,queue3");
        when(reprocessConfig.getBaseSQSUrl()).thenReturn("https://sqs/");

        // Setup mock messages
        QueueMessage<String> msg1 = org.mockito.Mockito.mock(QueueMessage.class);
        when(msg1.getPayload()).thenReturn(CONTENT);
        when(msg1.getReceiptHandle()).thenReturn("r1");

        QueueMessage<String> msg2 = org.mockito.Mockito.mock(QueueMessage.class);
        when(msg2.getPayload()).thenReturn(CONTENT);
        when(msg2.getReceiptHandle()).thenReturn("r2");

        QueueMessage<String> msg3 = org.mockito.Mockito.mock(QueueMessage.class);
        when(msg3.getPayload()).thenReturn(CONTENT);
        when(msg3.getReceiptHandle()).thenReturn("r3");

        // Different responses for each queue
        when(sqsClient.listMessages(any(), any(Integer.class), any(Integer.class)))
                .thenReturn(Collections.singletonList(msg1))  // queue1: 1 message
                .thenReturn(Collections.emptyList())
                .thenReturn(java.util.Arrays.asList(msg2, msg3))  // queue2: 2 messages
                .thenReturn(Collections.emptyList())
                .thenReturn(Collections.emptyList())  // queue3: 0 messages
                .thenReturn(Collections.emptyList());

        when(client.execute(any())).thenReturn(new SearchResult(new Gson()));

        // Execute
        ReprocessResponse response = service.reprocessAllDLQ();

        // Verify
        assertThat(response.getTrackingId()).isNotNull();
        assertThat(response.getMessages().size()).isEqualTo(3);  // One response per queue

        // Verify all 3 messages were processed
        verify(sqsClient, times(3)).sendMessage(any(), any());
        verify(sqsClient, times(3)).deleteMessage(any(), any());
    }

    @Test
    public void reprocessAllDLQHandlesEmptyQueues() throws Exception {
        // Setup multiple queues but all empty
        when(reprocessConfig.getQueues()).thenReturn("emptyQueue1,emptyQueue2");
        when(reprocessConfig.getBaseSQSUrl()).thenReturn("https://sqs/");

        when(sqsClient.listMessages(any(), any(Integer.class), any(Integer.class)))
                .thenReturn(Collections.emptyList());

        // Execute
        ReprocessResponse response = service.reprocessAllDLQ();

        // Verify
        assertThat(response.getTrackingId()).isNotNull();
        assertThat(response.getMessages().size()).isEqualTo(2);  // One response per queue
        assertThat(response.getMessages().get(0).toString()).contains("Msg count :0");
        assertThat(response.getMessages().get(1).toString()).contains("Msg count :0");

        // Verify no messages were sent or deleted
        verify(sqsClient, never()).sendMessage(any(), any());
        verify(sqsClient, never()).deleteMessage(any(), any());
    }

    @Test
    public void reprocessAllDLQThrowsExceptionWhenQueueFails() throws Exception {
        // Setup multiple queues where second one fails
        when(reprocessConfig.getQueues()).thenReturn("goodQueue,badQueue,anotherGoodQueue");
        when(reprocessConfig.getBaseSQSUrl()).thenReturn("https://sqs/");

        QueueMessage<String> msg1 = org.mockito.Mockito.mock(QueueMessage.class);
        when(msg1.getPayload()).thenReturn(CONTENT);
        when(msg1.getReceiptHandle()).thenReturn("r1");

        when(sqsClient.listMessages(any(), any(Integer.class), any(Integer.class)))
                .thenReturn(Collections.singletonList(msg1))  // goodQueue: success
                .thenReturn(Collections.emptyList())
                .thenThrow(new RuntimeException("SQS error"));  // badQueue: failure

        when(client.execute(any())).thenReturn(new SearchResult(new Gson()));

        // Execute - should throw exception and stop processing
        assertThatExceptionOfType(ReprocessException.class)
                .isThrownBy(() -> service.reprocessAllDLQ())
                .withMessageContaining("SQS error");

        // Verify only first queue was processed (second failed, third never reached)
        verify(sqsClient, times(1)).sendMessage(any(), any());
        verify(sqsClient, times(1)).deleteMessage(any(), any());
    }

    @Test
    public void reprocessAllDLQAggregatesAllQueueResponses() throws Exception {
        when(reprocessConfig.getQueues()).thenReturn("q1,q2");
        when(reprocessConfig.getBaseSQSUrl()).thenReturn("https://sqs/");

        QueueMessage<String> msg = org.mockito.Mockito.mock(QueueMessage.class);
        when(msg.getPayload()).thenReturn(CONTENT);
        when(msg.getReceiptHandle()).thenReturn("r");

        when(sqsClient.listMessages(any(), any(Integer.class), any(Integer.class)))
                .thenReturn(Collections.singletonList(msg))
                .thenReturn(Collections.emptyList())
                .thenReturn(Collections.singletonList(msg))
                .thenReturn(Collections.emptyList());

        when(client.execute(any())).thenReturn(new SearchResult(new Gson()));

        ReprocessResponse response = service.reprocessAllDLQ();

        // Verify single tracking ID for entire operation
        assertThat(response.getTrackingId()).isNotNull();

        // Verify responses aggregated from both queues
        assertThat(response.getMessages().size()).isEqualTo(2);
        verify(sqsClient, times(2)).sendMessage(any(), any());
    }

    @Test
    public void downloadAndPurgeDLQHandlesExceptionGracefully() {
        when(sqsClient.listMessages(any(), any(Integer.class), any(Integer.class)))
                .thenThrow(new RuntimeException("Unexpected SQS error"));
        PurgeResponse response = service.downloadAndPurgeDLQ("queueEx");
        assertThat(response.getPreSignedUrl()).isNull();
        assertThat(response.getFileName()).isNull();
        assertThat(response.getNumberOfMessagesAffected()).isEqualTo("0");
    }

    // Tests for reprocessWorkflowFromStartRun (deprecated method)


    @Test
    public void shouldThrowExceptionWhenStartRunDataInvalid() throws Exception {
        // Setup - both closeRun and startRun return invalid data
        when(reprocessResolver.buildCloseRunRequest(any(), any())).thenReturn(new SearchSourceBuilder());

        // First call returns invalid (no queue name)
        ReprocessData invalidCloseRun = ReprocessData.builder().content(CONTENT).build();
        when(reprocessResolver.buildSQSContentQueueResponse(any())).thenReturn(invalidCloseRun);

        // Fallback to startRun also returns invalid
        when(reprocessResolver.buildStartRunRequest(any(), any())).thenReturn(new SearchSourceBuilder());
        ReprocessData invalidStartRun = ReprocessData.builder().content(CONTENT).build(); // Missing queueName
        when(reprocessResolver.buildContentQueueResponse(any())).thenReturn(invalidStartRun);

        when(client.execute(any())).thenReturn(new SearchResult(new Gson()));

        // Execute - should throw exception
        assertThatExceptionOfType(ReprocessException.class)
                .isThrownBy(() -> service.reprocessWorkflow("workflowId", "runId"))
                .satisfies(ex -> {
                    assertThat(ex.getReprocessResponse()).isNotNull();
                    assertThat(ex.getReprocessResponse().getMessages()).hasToString("[Couldn't find Queue/MetaData]");
                });

        // Verify no message sent
        verify(sqsClient, never()).sendMessage(any(), any());
    }

    @Test
    public void shouldThrowExceptionWhenStartRunDataHasNullContent() throws Exception {
        // Setup
        when(reprocessResolver.buildCloseRunRequest(any(), any())).thenReturn(new SearchSourceBuilder());
        when(reprocessResolver.buildSQSContentQueueResponse(any())).thenReturn(ReprocessData.builder().build());

        when(reprocessResolver.buildStartRunRequest(any(), any())).thenReturn(new SearchSourceBuilder());
        // StartRun returns data with queueName but null content
        ReprocessData startRunData = ReprocessData.builder()
                .queueName("queue")
                .content(null) // null content
                .build();
        when(reprocessResolver.buildContentQueueResponse(any())).thenReturn(startRunData);

        when(client.execute(any())).thenReturn(new SearchResult(new Gson()));

        // Execute
        assertThatExceptionOfType(ReprocessException.class)
                .isThrownBy(() -> service.reprocessWorkflow("workflowId", "runId"))
                .satisfies(ex -> {
                    assertThat(ex.getReprocessResponse().getMessages()).hasToString("[Couldn't find Queue/MetaData]");
                });

        verify(sqsClient, never()).sendMessage(any(), any());
    }
}
