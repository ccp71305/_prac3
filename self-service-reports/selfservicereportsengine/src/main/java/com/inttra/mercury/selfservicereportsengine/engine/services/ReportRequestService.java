package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.ReportRequestDao;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.util.List;

@Slf4j
public class ReportRequestService {

    private ReportRequestDao reportRequestDao;

    @Inject
    public ReportRequestService(ReportRequestDao reportRequestDao) {
        this.reportRequestDao = reportRequestDao;
    }

    @Transactional
    public List<ReportRequest> getNewRequests(int batchSize) {
        return reportRequestDao.getNewRequests(batchSize);
    }
}
