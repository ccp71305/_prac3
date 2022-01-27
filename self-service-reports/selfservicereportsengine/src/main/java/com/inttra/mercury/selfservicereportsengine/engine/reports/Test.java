package com.inttra.mercury.selfservicereportsengine.engine.reports;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.engine.services.ReportRequestService;
import com.inttra.mercury.selfservicereportsengine.engine.utils.S3Service;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Test extends Report {

    public Test(ReportRequestService reportRequestService, S3Service s3Service) {
        super(reportRequestService, s3Service);
    }

    @Override
    protected Report getNewInstance() {
        return null;
    }

    @Override
    protected void preExecute() {
     log.debug("PreExecuted");
    }

    @Override
    protected void execute() {
        log.debug("Executed");
    }

    @Override
    protected void postExecute() {
        log.debug("PostExecuted");
    }
}
