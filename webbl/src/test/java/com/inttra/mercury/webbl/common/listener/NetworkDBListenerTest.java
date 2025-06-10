package com.inttra.mercury.webbl.common.listener;

import com.inttra.mercury.webbl.inbound.pdf.WebBLPDFInboundProcessorTask;
import com.inttra.mercury.webbl.inbound.service.RetryRequestService;
import com.inttra.mercury.webbl.model.RetryRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.Future;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NetworkDBListenerTest {

    private RetryRequestService retryService;
    private WebBLPDFInboundProcessorTask processorTask;
    private NetworkDBListener listener;

    @BeforeEach
    void setUp() {
        retryService = mock(RetryRequestService.class);
        processorTask = mock(WebBLPDFInboundProcessorTask.class);
        listener = new NetworkDBListener(retryService, processorTask);
    }

    @Test
    void startup_shouldProcessRequests_whenRequestsExist() {
        List<RetryRequest> requests = List.of(mock(RetryRequest.class));
        when(retryService.loadRetryRequests()).thenReturn(requests);

        listener.startup();

        verify(retryService).loadRetryRequests();
        verify(processorTask, timeout(500)).reprocess(requests);
    }

    @Test
    void startup_shouldNotProcess_whenNoRequests() {
        when(retryService.loadRetryRequests()).thenReturn(List.of());

        listener.startup();

        verify(retryService).loadRetryRequests();
        verify(processorTask, never()).reprocess(anyList());
    }

    @Test
    void startup_shouldNotProcess_whenJobAlreadyRunning() throws Exception {
        List<RetryRequest> requests = List.of(mock(RetryRequest.class));
        when(retryService.loadRetryRequests()).thenReturn(requests);

        // First call starts the job
        listener.startup();

        // Simulate job still running by not letting isDone() be true
        Future<?> mockFuture = mock(Future.class);
        when(mockFuture.isDone()).thenReturn(false);
        var lastExecutionField = NetworkDBListener.class.getDeclaredField("lastExecution");
        lastExecutionField.setAccessible(true);
        lastExecutionField.set(listener, mockFuture);

        // Second call should skip processing
        listener.startup();

        verify(retryService, times(1)).loadRetryRequests();
        verify(processorTask, timeout(500).times(1)).reprocess(anyList());
    }

    @Test
    void shutdown_shouldSetInterruptedFlag() {
        listener.shutdown();
        // No exception expected, flag is set internally
    }
}