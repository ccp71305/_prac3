package com.inttra.mercury.txtracking.service;

import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.Message;
import com.amazonaws.services.sqs.model.ReceiveMessageRequest;
import com.amazonaws.services.sqs.model.ReceiveMessageResult;
import com.google.gson.Gson;
import com.inttra.mercury.txtracking.config.ReprocessConfig;
import com.inttra.mercury.txtracking.model.ReprocessData;
import io.searchbox.client.JestClient;
import io.searchbox.core.SearchResult;
import io.searchbox.core.Update;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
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
    private AmazonSQS sqsClient;
    @Mock
    private ReprocessResolver reprocessResolver;
    private ReprocessService service;

    @Before
    public void setUp() {
        service = new ReprocessService(reprocessConfig, client, sqsClient, reprocessResolver);
    }

    @Test
    public void shouldUpdateStatusAndPutMessageInQueue() throws Exception {
        //given
        when(reprocessResolver.buildStartRunRequest(any(), any())).thenReturn(new SearchSourceBuilder());
        ReprocessData reprocessData = ReprocessData.builder().content("content").queueName("queueName").build();

        when(reprocessResolver.buildContentQueueResponse(any())).thenReturn(reprocessData);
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
        when(reprocessResolver.buildStartRunRequest(any(), any())).thenReturn(new SearchSourceBuilder());
        ReprocessData reprocessData = ReprocessData.builder().content("content").build();

        //when
        when(reprocessResolver.buildContentQueueResponse(any())).thenReturn(reprocessData);
        //then
        assertThatExceptionOfType(ReprocessException.class).isThrownBy(() ->
                service.reprocessWorkflow("workflowId", "runId"));
    }

    @Test
    public void shouldThrowErrorWhenWorkflowIdNotFound() throws Exception {
        //given
        when(reprocessResolver.buildStartRunRequest(any(), any())).thenReturn(new SearchSourceBuilder());
        ReprocessData reprocessData = ReprocessData.builder().build();

        //when
        when(reprocessResolver.buildContentQueueResponse(any())).thenReturn(reprocessData);
        //then
        assertThatExceptionOfType(ReprocessException.class).isThrownBy(() ->
                service.reprocessWorkflow("workflowId", "runId"));
    }

    @Test
    public void shouldUpdateStatusAndPutDLQMessageInQueue() throws Exception {
        //given
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(
                new ReceiveMessageResult().withMessages(new Message()),
                new ReceiveMessageResult());
        //when
        service.reprocessDLQ("queueName");
        //then
        verify(sqsClient).sendMessage(any(), any());
        verify(sqsClient).deleteMessage(any(), any());
        verify(client, times(0)).execute(any());
    }

    @Test
    public void shouldStopAfterProcessingMaxTries() throws Exception {
        //given
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenReturn(
                new ReceiveMessageResult().withMessages(new Message()));
        //when
        service.reprocessDLQ("queueName");

        //then
        verify(sqsClient, times(20)).receiveMessage(any(ReceiveMessageRequest.class));
        verify(sqsClient, times(20)).deleteMessage(any(), any());
    }


    @Test
    public void shouldThrowErrorWhenDLQQueueNotFound() throws Exception {
        when(sqsClient.receiveMessage(any(ReceiveMessageRequest.class))).thenThrow(new RuntimeException());
        assertThatExceptionOfType(ReprocessException.class).isThrownBy(() ->
                service.reprocessDLQ("queueName"));
    }
}
