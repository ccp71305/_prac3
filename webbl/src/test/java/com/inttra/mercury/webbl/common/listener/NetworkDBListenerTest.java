package com.inttra.mercury.webbl.common.listener;

import com.inttra.mercury.webbl.inbound.pdf.WebBLPDFInboundProcessorTask;
import com.inttra.mercury.webbl.inbound.service.RetryRequestService;
import com.inttra.mercury.webbl.model.RetryRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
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
    void startup_shouldSkipProcessing_whenJobAlreadyRunning() throws InterruptedException {
        List<RetryRequest> requests = List.of(mock(RetryRequest.class));
        when(retryService.loadRetryRequests()).thenReturn(requests);

        // Latch to keep the first job running while the second startup is called
        CountDownLatch holdFirstJob = new CountDownLatch(1);
        doAnswer(invocation -> {
            holdFirstJob.await(5, TimeUnit.SECONDS);
            return null;
        }).when(processorTask).reprocess(anyList());

        // First call submits the job (now held by the latch)
        listener.startup();

        // Give the executor thread a moment to start executing the task
        TimeUnit.MILLISECONDS.sleep(100);

        // Second call should see lastExecution is NOT done and skip
        listener.startup();

        // Release the first job
        holdFirstJob.countDown();

        // Only one load call — second startup was skipped
        verify(retryService, times(1)).loadRetryRequests();
    }

    @Test
    void startup_shouldProcessAgain_whenPreviousJobCompleted() throws InterruptedException {
        List<RetryRequest> requests = List.of(mock(RetryRequest.class));
        when(retryService.loadRetryRequests()).thenReturn(requests);

        // First call
        listener.startup();
        // Wait for the async task to finish
        TimeUnit.MILLISECONDS.sleep(200);

        // Second call should succeed because the first job is done
        listener.startup();

        verify(retryService, times(2)).loadRetryRequests();
        verify(processorTask, timeout(500).times(2)).reprocess(anyList());
    }

    @Test
    void startup_shouldHandleException_whenLoadThrowsRuntimeException() {
        when(retryService.loadRetryRequests()).thenThrow(new RuntimeException("DB connection failed"));

        // Should not throw — the catch(Throwable) block handles it
        listener.startup();

        verify(retryService).loadRetryRequests();
        verify(processorTask, never()).reprocess(anyList());
    }

    @Test
    void shutdown_shouldSetInterruptedFlagAndShutdownExecutor() {
        listener.shutdown();
        // After shutdown, startup should be skipped due to interrupted flag
        listener.startup();
        verify(retryService, never()).loadRetryRequests();
    }

    @Test
    void shutdown_thenStartup_shouldNotProcess() {
        List<RetryRequest> requests = List.of(mock(RetryRequest.class));
        when(retryService.loadRetryRequests()).thenReturn(requests);

        // Process normally first
        listener.startup();
        verify(retryService).loadRetryRequests();

        // Shutdown
        listener.shutdown();

        // Should skip processing after shutdown
        listener.startup();
        verify(retryService, times(1)).loadRetryRequests();
    }
}