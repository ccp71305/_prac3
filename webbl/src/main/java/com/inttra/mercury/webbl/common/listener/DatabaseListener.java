package com.inttra.mercury.webbl.common.listener;

import com.google.inject.Inject;
import com.inttra.mercury.webbl.inbound.pdf.WebBLPDFInboundProcessorTask;
import com.inttra.mercury.webbl.inbound.service.RetryRequestService;
import com.inttra.mercury.webbl.model.RetryRequest;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Slf4j
public class DatabaseListener implements Listener {
    private final ExecutorService executorService;
    private final RetryRequestService retryService;
    private final WebBLPDFInboundProcessorTask processorTask;
    private volatile boolean interrupted = false;
    private Future<?> lastExecution;

    @Inject

    public DatabaseListener(RetryRequestService retryService, WebBLPDFInboundProcessorTask reprocessTask) {
        this.executorService = Executors.newSingleThreadExecutor();
        this.retryService = retryService;
        this.processorTask = reprocessTask;
    }

    @Override
    public void startup() {
        log.debug("Listener {} starting.", getClass().getName());
        try {
            if (!isStop() && (lastExecution == null || lastExecution.isDone())) {
                pollAndExecute();
            } else {
                log.info("Another Job already in progress, skipping current one");
            }
        } catch (Throwable ex) {
            log.error("Exception in {} Listener :", getClass().getName(), ex);
        }
    }

    @Override
    public void shutdown() {
        interrupted = true;
    }

    private void pollAndExecute() {
        List<RetryRequest> retryRequests = retryService.loadRetryRequests();
        log.info("Number of records found for retry :{}", retryRequests == null ? 0 : retryRequests.size());
        if (retryRequests != null && !retryRequests.isEmpty()) {
            lastExecution = executorService.submit(() -> processorTask.reprocess(retryRequests));
        } else {
            log.debug("No Requests found for processing");
        }
    }

    private boolean isStop() {
        return Thread.currentThread().isInterrupted() || interrupted;
    }
}