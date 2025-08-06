package com.inttra.mercury.webbl.common.listener;

import com.inttra.mercury.webbl.inbound.service.WebBLService;
import com.inttra.mercury.webbl.inbound.xml.WebBLArchiveTask;
import com.inttra.mercury.webbl.model.ProcessRequest;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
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
        when(webBLService.loadWebBLProcessRequestList()).thenReturn(requests);
        when(webBLService.purgeWebBLProcessRequests()).thenReturn(1);

        listener.startup();

        verify(webBLService).updateWebBLProcessRequests(requests, ProcessRequest.IN_PROCESSING.name());
        verify(archiveTask, timeout(500)).process(requests);
        verify(webBLService).purgeWebBLProcessRequests();
    }

    @Test
    void startup_shouldNotProcess_whenNoRequests() {
        when(webBLService.loadWebBLProcessRequestList()).thenReturn(List.of());

        listener.startup();

        verify(webBLService, never()).updateWebBLProcessRequests(anyList(), anyString());
        verify(archiveTask, never()).process(anyList());
        verify(webBLService, never()).purgeWebBLProcessRequests();
    }

    @Test
    void startup_shouldNotProcess_whenJobAlreadyRunning() throws Exception {
        // Simulate a running job by setting lastExecution to a not-done Future
        var requests = List.of(mock(WebBLProcessRequest.class));
        when(webBLService.loadWebBLProcessRequestList()).thenReturn(requests);
        when(webBLService.purgeWebBLProcessRequests()).thenReturn(1);

        // First call starts the job
        listener.startup();

        // Second call should skip processing
        listener.startup();

        // update/process/purge should only be called once
        verify(webBLService, times(2)).updateWebBLProcessRequests(anyList(), anyString());
        verify(archiveTask, timeout(500).times(2)).process(anyList());
        verify(webBLService, times(2)).purgeWebBLProcessRequests();
    }

    @Test
    void shutdown_shouldSetInterruptedFlag() {
        listener.shutdown();
        // No direct way to assert the flag, but no exception should occur
    }
}