package com.inttra.mercury.selfservicereportsengine.engine.reports;

import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Test extends Report {
    public Test() {
        super();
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
