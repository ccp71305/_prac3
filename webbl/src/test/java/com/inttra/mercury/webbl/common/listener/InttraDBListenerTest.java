package com.inttra.mercury.webbl.common.listener;

import com.inttra.mercury.webbl.inbound.service.WebBLService;
import com.inttra.mercury.webbl.inbound.xml.WebBLArchiveTask;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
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

class InttraDBListenerTest {

    private WebBLService webBLService;
    private WebBLArchiveTask archiveTask;
    private InttraDBListener listener;

    @BeforeEach
    void setUp() {
        webBLService = mock(WebBLService.class);
        archiveTask = mock(WebBLArchiveTask.class);
        listener = new InttraDBListener(webBLService, archiveTask);
    }

    @Test
    void startup_shouldProcessRequests_whenRequestsExist() {
        List<WebBLProcessRequest> requests = List.of(mock(WebBLProcessRequest.class));
        when(webBLService.claimAndLoadWebBLProcessRequests()).thenReturn(requests);
        when(webBLService.purgeWebBLProcessRequests()).thenReturn(1);

        listener.startup();

        verify(webBLService).claimAndLoadWebBLProcessRequests();
        verify(archiveTask, timeout(500)).process(requests);
        verify(webBLService).purgeWebBLProcessRequests();
    }

    @Test
    void startup_shouldNotProcess_whenNoRequests() {
        when(webBLService.claimAndLoadWebBLProcessRequests()).thenReturn(List.of());

        listener.startup();

        verify(webBLService).claimAndLoadWebBLProcessRequests();
        verify(archiveTask, never()).process(anyList());
        verify(webBLService, never()).purgeWebBLProcessRequests();
    }

    @Test
    void startup_shouldSkipProcessing_whenJobAlreadyRunning() throws InterruptedException {
        var requests = List.of(mock(WebBLProcessRequest.class));
        when(webBLService.claimAndLoadWebBLProcessRequests()).thenReturn(requests);
        when(webBLService.purgeWebBLProcessRequests()).thenReturn(1);

        // Latch to keep the first job running while the second startup is called
        CountDownLatch holdFirstJob = new CountDownLatch(1);
        doAnswer(invocation -> {
            holdFirstJob.await(5, TimeUnit.SECONDS);
            return null;
        }).when(archiveTask).process(anyList());

        // First call submits the job (now held by the latch)
        listener.startup();

        // Give the executor thread a moment to start executing the task
        TimeUnit.MILLISECONDS.sleep(100);

        // Second call should see lastExecution is NOT done and skip
        listener.startup();

        // Release the first job
        holdFirstJob.countDown();

        // Only one claim call — second startup was skipped
        verify(webBLService, times(1)).claimAndLoadWebBLProcessRequests();
        verify(webBLService, times(1)).purgeWebBLProcessRequests();
    }

    @Test
    void startup_shouldProcessAgain_whenPreviousJobCompleted() throws InterruptedException {
        var requests = List.of(mock(WebBLProcessRequest.class));
        when(webBLService.claimAndLoadWebBLProcessRequests()).thenReturn(requests);
        when(webBLService.purgeWebBLProcessRequests()).thenReturn(1);

        // First call
        listener.startup();
        // Wait for the async task to finish
        TimeUnit.MILLISECONDS.sleep(200);

        // Second call should succeed because the first job is done
        listener.startup();

        verify(webBLService, times(2)).claimAndLoadWebBLProcessRequests();
        verify(archiveTask, timeout(500).times(2)).process(anyList());
        verify(webBLService, times(2)).purgeWebBLProcessRequests();
    }

    @Test
    void startup_shouldSkipProcessing_whenShutdownCalledFirst() {
        listener.shutdown();

        listener.startup();

        verify(webBLService, never()).claimAndLoadWebBLProcessRequests();
        verify(archiveTask, never()).process(anyList());
        verify(webBLService, never()).purgeWebBLProcessRequests();
    }

    @Test
    void startup_shouldHandleException_whenClaimThrowsRuntimeException() {
        when(webBLService.claimAndLoadWebBLProcessRequests()).thenThrow(new RuntimeException("DB connection failed"));

        // Should not throw — the catch(Throwable) block handles it
        listener.startup();

        verify(webBLService).claimAndLoadWebBLProcessRequests();
        verify(archiveTask, never()).process(anyList());
        verify(webBLService, never()).purgeWebBLProcessRequests();
    }

    @Test
    void shutdown_shouldSetInterruptedFlagAndShutdownExecutor() {
        listener.shutdown();
        // After shutdown, startup should be skipped
        listener.startup();
        verify(webBLService, never()).claimAndLoadWebBLProcessRequests();
    }

    @Test
    void shutdown_thenStartup_shouldNotProcess() {
        var requests = List.of(mock(WebBLProcessRequest.class));
        when(webBLService.claimAndLoadWebBLProcessRequests()).thenReturn(requests);
        when(webBLService.purgeWebBLProcessRequests()).thenReturn(1);

        // Process normally first
        listener.startup();
        verify(webBLService).claimAndLoadWebBLProcessRequests();

        // Shutdown
        listener.shutdown();

        // Should skip processing after shutdown
        listener.startup();
        verify(webBLService, times(1)).claimAndLoadWebBLProcessRequests();
    }
}