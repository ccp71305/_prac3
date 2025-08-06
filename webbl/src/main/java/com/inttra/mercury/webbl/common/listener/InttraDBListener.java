package com.inttra.mercury.webbl.common.listener;

import com.google.inject.Inject;
import com.inttra.mercury.webbl.inbound.service.WebBLService;
import com.inttra.mercury.webbl.inbound.xml.WebBLArchiveTask;
import com.inttra.mercury.webbl.model.ProcessRequest;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Slf4j
public class InttraDBListener implements Listener {
    private final ExecutorService executorService;
    private final WebBLService webBLService;
    private volatile boolean interrupted = false;
    private Future<?> lastExecution;
    private final WebBLArchiveTask archiveTask;

    @Inject
    public InttraDBListener(WebBLService webBLService, WebBLArchiveTask archiveTask) {
        this.archiveTask = archiveTask;
        this.executorService = Executors.newSingleThreadExecutor();
        this.webBLService = webBLService;
    }

    @Override
    public void startup() {
        log.debug("INTTRA DB Listener {} starting.", getClass().getName());
        try {
            if (!isStop() && (lastExecution == null || lastExecution.isDone())) {
                pollAndExecute();
            } else {
                log.info("Another Job already in progress, skipping current one for INTTRA DB Listener");
            }
        } catch (Throwable ex) {
            log.error("Exception in {} INTTRA DB Listener :", getClass().getName(), ex);
        }
    }

    @Override
    public void shutdown() {
        interrupted = true;
    }

    private void pollAndExecute() {
        List<WebBLProcessRequest> processRequests = webBLService.loadWebBLProcessRequestList();
        log.info("Number of Web BL found for archiving to S3 :{}", processRequests == null ? 0 : processRequests.size());
        if (processRequests != null && !processRequests.isEmpty()) {
            webBLService.updateWebBLProcessRequests(processRequests, ProcessRequest.IN_PROCESSING.name());
            executorService.execute(() -> archiveTask.process(processRequests));
            Integer purgedRecords = webBLService.purgeWebBLProcessRequests();
            log.info("Number of Web BL records purged from DB :{}", purgedRecords);
        } else {
            log.debug("No Web BL records found for archiving to S3");
        }
    }

    private boolean isStop() {
        return Thread.currentThread().isInterrupted() || interrupted;
    }
}
