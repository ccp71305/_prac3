package com.inttra.mercury.selfservicereportsengine.engine.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper.ReportMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class ReportRequestDao {

    private ReportMapper reportMapper;

    @Inject
    public ReportRequestDao(ReportMapper reportMapper) {
        this.reportMapper = reportMapper;
    }

    public List<ReportRequest> getNewRequests(int batchSize) {
        List<ReportRequest> newRequests = reportMapper.getReportRequests(batchSize);
        if(newRequests != null && !newRequests.isEmpty()) {
            reportMapper.updateRequestToQueued(newRequests);
        }
        return newRequests;
    }

}
