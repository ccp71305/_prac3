package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ReportService {

    private ReportProcessFactory reportProcessFactory;

    @Inject
    public ReportService(ReportProcessFactory reportProcessFactory) {
        this.reportProcessFactory = reportProcessFactory;
        log.debug("Loading Report Service");
    }

    public void processReport(ReportRequest reportRequest) {
        String request = JsonSupport.toJson(reportRequest);
        log.info(String.format("ThreadId: %s -  Request -  %s", Thread.currentThread().getId(), request));

        /* A new instance of report object (AutoCloseable) is created for every report request.
         Hence the object is defined withing the try-with resource statement
         The close method is invoked automatically on objects managed by the try-with-resources statement.
        */
        try (Report newInstance = this.reportProcessFactory.get(reportRequest.getReportShortName())) {
            newInstance.createReport(reportRequest);
        } catch (Exception ex) {
            log.error("Error while executing report: " + JsonSupport.toJson(reportRequest), ex);
        }
    }
}
