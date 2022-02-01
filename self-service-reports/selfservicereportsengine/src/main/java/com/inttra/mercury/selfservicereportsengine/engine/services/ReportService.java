package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ReportService {

    private ReportRequestService reportRequestService;
    @Inject
    public ReportService(ReportRequestService reportRequestService) {
        this.reportRequestService = reportRequestService;
        log.debug("Loading Report Service");
    }

    public void processReport(ReportRequest reportRequest) {
        String request = JsonSupport.toJson(reportRequest);
        log.info(String.format("ThreadId: %s -  Request -  %s", Thread.currentThread().getId(), request));

        Report report = ReportRequestMapper.getReport(reportRequest.getReportShortName());
        report.setReportRequestService(reportRequestService);
        report.createReport(reportRequest);


    }
}
