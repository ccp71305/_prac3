package com.inttra.mercury.selfservicereportsengine.engine.common;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.listener.Listener;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
public class OracleDBListener implements Listener {

    public static final String REPORT_PROCESSOR = "ReportProcessor";
    public static final int MAX_BATCH_SIZE = 15;
    private final ReportRequestService reportRequestService;
    private volatile boolean interrupted = false;
    private ThreadPoolExecutor executorService;
    private ReportService reportService;
    private SelfServiceReportConfig config;


    @Inject
    public OracleDBListener(ReportRequestService reportRequestService,
                            @Named(REPORT_PROCESSOR) ThreadPoolExecutor executorService,
                            ReportService reportService) {
        log.debug("Loading Oracle db listener");
        this.reportRequestService = reportRequestService;
        this.executorService = executorService;
        this.reportService = reportService;
    }

    @Override
    public void startup() {
        log.debug("Listener " + getClass().getName() + " starting.");
        int batchSize = 0;
        try {
            if (!isStop()) {
                int queueRemainingCapacity = executorService.getQueue().remainingCapacity();
                batchSize = queueRemainingCapacity > MAX_BATCH_SIZE ? MAX_BATCH_SIZE : queueRemainingCapacity;
                log.debug(String.format("Configured batch size %s, Queue remaining capacity %s, actual batch size %s. ",
                        MAX_BATCH_SIZE, queueRemainingCapacity, batchSize));
                pollAndExecute(batchSize);
            }
        }  catch (Throwable ex) {
            log.error("Exception in " + getClass().getName() + " Listener :", ex);
        }
    }

    /**
     * Stops the listener
     * Interrupt to stop the listener thread which is running in a loop
     */
    @Override
    public void shutdown() {
        interrupted = true;
    }

    private boolean isStop() {
        return Thread.currentThread().isInterrupted() || interrupted;
    }

    private void pollAndExecute(int batchSize) {
        if(batchSize > 0) {
            List<ReportRequest> reportRequestList = reportRequestService.getNewRequests(batchSize);
            if(reportRequestList != null && !reportRequestList.isEmpty()) {
                log.debug("Number of requests received : " + reportRequestList.size());
                reportRequestList.forEach(reportRequest -> {
                    executorService.submit(() -> {
                        reportService.processReport(reportRequest);
                    });
                });
            }
        }
        else {
            log.debug("All threads are busy so skip polling");
        }
    }
}
