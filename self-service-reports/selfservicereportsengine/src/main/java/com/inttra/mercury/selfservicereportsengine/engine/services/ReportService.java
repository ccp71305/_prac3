package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.util.JsonSupport;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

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

        this.reportProcessFactory.get(reportRequest.getReportShortName())
                .createReport(reportRequest);
    }
}
