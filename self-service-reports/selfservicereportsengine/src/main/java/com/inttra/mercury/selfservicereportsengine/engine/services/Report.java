package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REQUEST_LOG_FORMAT;

@Slf4j
public abstract class Report {

    private ReportRequestService reportRequestService;

    @Getter
    private RequestParameters requestParameters;

    @Getter
    @Setter
    private ReportOutput reportOutput;

    @Getter
    private long requestId;

    public Report(ReportRequestService reportRequestService) {
        this.reportRequestService = reportRequestService;
    }


    public void createReport(long requestId) {

        this.requestId = requestId;

        try {
            log.info(String.format(REQUEST_LOG_FORMAT, this.requestId, "Started"));
            DateTime startDateTime = DateTime.now();
            reportRequestService.updateStatusToBeginProcessing(this.requestId);
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "Status updated to BEGIN_PROCESSING"));

            this.requestParameters = reportRequestService.getRequestParameters(this.requestId);
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "Parameters fetched."));

            preExecute();
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "'Pre-Execute' completed"));

            execute();
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "'Execute' Completed."));

            postExecute();
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "'Post-Execute' Completed."));




            reportRequestService.updateStatusToEndProcessing(this.requestId);
        }
        catch (Exception ex) {

        }

    }

    protected abstract void preExecute();

    protected abstract void execute();

    protected abstract void postExecute();

    private void save() {
        if(reportOutput == null || reportOutput.getReportFileList() == null || reportOutput.getReportFileList().isEmpty()) {
            throw new IllegalStateException("Report output not generated:");
        }


    }
}
