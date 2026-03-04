package com.inttra.mercury.webbl.inbound.zip;

import com.inttra.mercury.cloudsdk.messaging.api.QueueMessage;
import com.inttra.mercury.cloudsdk.notification.workflow.MetaData;
import com.inttra.mercury.webbl.common.s3.S3WorkspaceService;
import com.inttra.mercury.webbl.config.WebBLConfig;
import com.inttra.mercury.webbl.model.WebBLResult;
import com.inttra.mercury.webbl.outbound.services.OutboundService;
import com.inttra.mercury.webbl.util.Json;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.function.Consumer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class WebBLZipInboundProcessorTaskTest {

    private S3WorkspaceService s3WorkspaceService;
    private OutboundService outboundService;
    private ExecutorService executorService;
    private WebBLConfig webBLConfig;
    private WebBLZipInboundProcessorTask task;

    @BeforeEach
    void setUp() {
        s3WorkspaceService = mock(S3WorkspaceService.class);
        outboundService = mock(OutboundService.class);
        executorService = mock(ExecutorService.class);
        webBLConfig = mock(WebBLConfig.class);
        task = new WebBLZipInboundProcessorTask(s3WorkspaceService, outboundService, executorService, webBLConfig);
    }

    @SuppressWarnings("unchecked")
    @Test
    void execute_withValidMessage_returnsWebBLResult() {
        QueueMessage<String> message = mock(QueueMessage.class);
        MetaData metaData = MetaData.parseJson("{\"bucket\":\"bucket\",\"fileName\":\"file.txt\",\"messageId\":\"msgid\",\"workflowId\":\"workflowid\"}");
        when(message.getPayload()).thenReturn(Json.toJsonString(metaData));

        WebBLResult result = task.execute(message, m -> {
        });

        assertThat(result).isNotNull();
    }

    @SuppressWarnings("unchecked")
    @Test
    void execute_withInvalidJson_returnsWebBLResult() {
        QueueMessage<String> message = mock(QueueMessage.class);
        when(message.getPayload()).thenReturn("not a json");

        WebBLResult result = task.execute(message, m -> {
        });

        assertThat(result).isNotNull();
    }

    @SuppressWarnings("unchecked")
    @Test
    void process_submitsTaskToExecutor() throws Exception {
        Future<?> ft = mock(Future.class);
        doReturn(ft).when(executorService).submit(any(Runnable.class));

        QueueMessage<String> message = mock(QueueMessage.class);
        List<QueueMessage<String>> messages = List.of(message);
        Consumer<QueueMessage<String>> callback = m -> {
        };

        Future<?> result = task.process(messages, callback);

        assertThat(result).isSameAs(ft);
        verify(executorService).submit(any(Runnable.class));
    }

    @SuppressWarnings("unchecked")
    @Test
    void executeList_withNullOrEmpty_doesNothing() {
        // Should not throw
        task.execute((List<QueueMessage<String>>) null, m -> {
        });
        task.execute(List.of(), m -> {
        });
    }

    @SuppressWarnings("unchecked")
    @Test
    void executeList_withMessages_callsExecutePerMessage() {
        QueueMessage<String> msg = mock(QueueMessage.class);
        WebBLZipInboundProcessorTask spyTask = spy(task);
        doReturn(WebBLResult.builder().build()).when(spyTask).execute(any(QueueMessage.class), any());

        spyTask.execute(List.of(msg), m -> {
        });

        verify(spyTask).execute(any(QueueMessage.class), any());
    }

    public Future<String> dummyFutureMethod() {
        return CompletableFuture.completedFuture("dummy result");
    }
}