package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class ReportProcessFactory {

    private Map<String, Report> reportMap;

    @Inject
    public ReportProcessFactory(Map<String, Report> reportMap) {
        this.reportMap = reportMap;
    }

    public Report get(String reportShortName) {
        Report report = reportMap.getOrDefault(reportShortName, null);
        if(report == null) {
            throw new IllegalArgumentException("No implementation found for report: " + reportShortName);
        }
        return report.getNewInstance();
    }
}
