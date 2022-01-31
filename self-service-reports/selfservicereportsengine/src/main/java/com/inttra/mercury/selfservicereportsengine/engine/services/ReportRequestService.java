package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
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

    public RequestParameters getRequestParameters(long requestId) {
        RequestParameters requestParameters = reportRequestDao.getRequestParameters(requestId);
        if(requestParameters == null ||
                Strings.isNullOrEmpty(requestParameters.getReportName()) ||
                requestParameters.getRequestParameterList() == null ||
                requestParameters.getRequestParameterList().isEmpty()) {
            throw new IllegalArgumentException("Invalid requestId, no parameters found for requestId: " + requestId);
        }
        return requestParameters;
    }

    public void updateStatusToBeginProcessing(long requestId) {
        reportRequestDao.updateRequestStatusToBeginProcessing(requestId);
    }

    public void updateStatusToEndProcessing(long requestId) {
        reportRequestDao.updateRequestStatusToEndProcessing(requestId);
    }

    public void updateStatusToErrored(long requestId) {
        reportRequestDao.updateRequestStatusTErrored(requestId);
    }

    public void persistReportResults(long requestId, String outputType, byte[] output) {
        if(Strings.isNullOrEmpty(outputType) || output == null || output.length == 0) {
            throw new IllegalArgumentException("Invalid arguments while persisting report results");
        }
        reportRequestDao.persistResults(requestId, outputType, output.length, output);
    }

}
