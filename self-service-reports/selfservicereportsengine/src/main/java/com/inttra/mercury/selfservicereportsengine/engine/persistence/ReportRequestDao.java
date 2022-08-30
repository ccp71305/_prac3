package com.inttra.mercury.selfservicereportsengine.engine.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper.ReportMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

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
            return reportMapper.getReportRequestDetails(newRequests.stream().map(ReportRequest::getRequestId).collect(Collectors.toList()));
        }
        return Collections.emptyList();
    }

    public RequestParameters getRequestParameters(long requestId) {
        return reportMapper.getRequestParameters(requestId);
    }

    public void updateRequestStatusToBeginProcessing(long requestId) {
        reportMapper.updateRequestToBeginProcessing(requestId);
    }

    public void updateRequestStatusToEndProcessing(long requestId) {
        reportMapper.updateRequestToEndProcessing(requestId);
    }

    public void updateRequestStatusToErrored(long requestId) {
        reportMapper.updateRequestToErrored(requestId);
    }

    public void persistResults(long requestId, String outputType, long outputSize, byte[] output) {
        if(reportMapper.hasResult(requestId) > 0) {
            reportMapper.updateReportResult(requestId, outputType, outputSize, output);
        }
        else {
            reportMapper.insertReportResult(requestId, outputType, outputSize, output);
        }
    }

    public boolean isRequestPresent(long requestId) {
        return reportMapper.getRequestCount(requestId) > 0;
    }

    public int getReprocessCount(long requestId) {
        return reportMapper.getReprocessCount(requestId);
    }

    public void reprocessRequest(long requestId) {
        reportMapper.updateRequestToSubmitted(requestId);
    }

    public void logDBError(long requestId, String errorMessage) {
        reportMapper.logDBError(requestId, errorMessage);
    }

    public void createReportGeneratedNotificationEvent(long requestId) {
        reportMapper.create_ReportGenerated_NotificationEvent(requestId);
    }

    public String getEmailOverrides(Long requestId) {
        return reportMapper.getEmailOverrides(requestId);
    }
}
