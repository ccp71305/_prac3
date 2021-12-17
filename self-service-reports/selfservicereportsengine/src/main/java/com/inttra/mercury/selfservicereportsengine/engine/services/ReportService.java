package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ReportService {
    @Inject
    public ReportService() {
        log.debug("Loading Report Service");

    }

    public void processReport(ReportRequest reportRequest) {
        String request = JsonSupport.toJson(reportRequest);
        log.info(request);
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
