package com.inttra.mercury.webbl.inbound.zip;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.messaging.model.MetaData;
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

    @Test
    void execute_withValidMessage_returnsWebBLResult() {
        Message message = new Message();
        MetaData metaData = MetaData.parseJson("{\"bucket\":\"bucket\",\"fileName\":\"file.txt\",\"messageId\":\"msgid\",\"workflowId\":\"workflowid\"}");
        message.setBody(Json.toJsonString(metaData));

        WebBLResult result = task.execute(message, m -> {
        });

        assertThat(result).isNotNull();
    }

    @Test
    void execute_withInvalidJson_returnsWebBLResult() {
        Message message = new Message();
        message.setBody("not a json");

        WebBLResult result = task.execute(message, m -> {
        });

        assertThat(result).isNotNull();
    }

    @Test
    void process_submitsTaskToExecutor() throws Exception {
        @SuppressWarnings("unchecked")
        Future<?> ft = mock(Future.class);
        doReturn(ft).when(executorService).submit(any(Runnable.class));

        List<Message> messages = List.of(new Message());
        Consumer<Message> callback = m -> {
        };

        Future<?> result = task.process(messages, callback);

        assertThat(result).isSameAs(ft);
        verify(executorService).submit(any(Runnable.class));
    }

    @Test
    void executeList_withNullOrEmpty_doesNothing() {
        // Should not throw
        task.execute((List<Message>) null, m -> {
        });
        task.execute(List.of(), m -> {
        });
    }

    @Test
    void executeList_withMessages_callsExecutePerMessage() {
        Message msg = new Message();
        WebBLZipInboundProcessorTask spyTask = spy(task);
        doReturn(WebBLResult.builder().build()).when(spyTask).execute(any(Message.class), any());

        spyTask.execute(List.of(msg), m -> {
        });

        verify(spyTask).execute(any(Message.class), any());
    }

    public Future<String> dummyFutureMethod() {
        return CompletableFuture.completedFuture("dummy result");
    }
}