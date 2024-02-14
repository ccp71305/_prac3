package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.selfservicereportsengine.engine.model.LocationCode;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.GeographyDao;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.ReportRequestDao;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.BadRequestException;
import java.util.List;

@Slf4j
public class ReportRequestService {

    private ReportRequestDao reportRequestDao;
    private GeographyDao geographyDao;

    @Inject
    public ReportRequestService(ReportRequestDao reportRequestDao, GeographyDao geographyDao) {
        this.reportRequestDao = reportRequestDao;
        this.geographyDao = geographyDao;
    }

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
        reportRequestDao.updateRequestStatusToErrored(requestId);
    }

    public void persistReportResults(long requestId, String outputType, byte[] output) {
        if(Strings.isNullOrEmpty(outputType) || output == null || output.length == 0) {
            throw new IllegalArgumentException("Invalid arguments while persisting report results");
        }
        reportRequestDao.persistResults(requestId, outputType, output.length, output);
    }

    public boolean reprocessRequest(long requestId) {
        if(!reportRequestDao.isRequestPresent(requestId)) {
            throw new BadRequestException("No request found for requestId: " + requestId);
        }else if (reportRequestDao.getReprocessCount(requestId) >= 9) { // max reprocessing count
            throw new BadRequestException("Max reprocessing attempt exceeded for request : " + requestId);
        }
        else {
            reportRequestDao.reprocessRequest(requestId);
            return true;
        }
    }

    public void logDBError(long requestId, String errorMessage) {
        reportRequestDao.logDBError(requestId, errorMessage);
    }

    public void sendReportGeneratedNotification(long requestId) {
        reportRequestDao.createReportGeneratedNotificationEvent(requestId);
    }

    public List<LocationCode> getLocationCodes(List<String> geographyAreaIdList) {
        return geographyDao.getLocationCodes(geographyAreaIdList);
    }

    /**
     * To fetch email overrides provides during report template scheduling
     * @param requestId
     * @return
     */
    public String getEmailOverrides(Long requestId) {
        return reportRequestDao.getEmailOverrides(requestId);
    }
}
