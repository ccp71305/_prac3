package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REQUEST_ERROR_LOG_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REQUEST_LOG_FORMAT;

@Slf4j
public abstract class Report {

    protected ReportRequestService reportRequestService;

    @Setter
    protected Injector injector;

    private RequestParameters requestParameters;

    @Getter
    @Setter
    private ReportOutput reportOutput = new ReportOutput();

    @Getter
    private long requestId;

    @Getter
    private ReportRequest reportRequest;

    public Report() {

    }

    public void createReport(ReportRequest reportRequest) {
        this.requestId = reportRequest.getRequestId();
        this.reportRequest = reportRequest;

        try {
            log.info(String.format(REQUEST_LOG_FORMAT, this.requestId, "Started"));
            DateTime startDateTime = DateTime.now();

            if(injector == null) {
                throw new IllegalStateException("Injector is not assigned");
            }

            getReportRequestService().updateStatusToBeginProcessing(this.requestId);
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "Status updated to BEGIN_PROCESSING"));

            this.requestParameters = getReportRequestService().getRequestParameters(this.requestId);
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "Parameters fetched."));

            // Set OutputType
            this.reportOutput.setZippedOutput(this.requestParameters.getBool(Parameter.ZipOutput));
            log.info(String.format(REQUEST_LOG_FORMAT, this.requestId, "Set OutputType - " + this.reportOutput.getOutputType()));

            preExecute();
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "'Pre-Execute' completed"));

            execute();
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "'Execute' Completed."));

            postExecute();
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "'Post-Execute' Completed."));

            persistOutput();
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "'Results Persisted."));

            getReportRequestService().updateStatusToEndProcessing(this.requestId);
        }
        catch (Exception ex) {
            log.error(String.format(REQUEST_ERROR_LOG_FORMAT, this.requestId, ex.getMessage()), ex);
        }
    }

    protected abstract void preExecute();

    protected abstract void execute();

    protected abstract void postExecute();

    private void persistOutput() {
        if(reportOutput == null || reportOutput.getReportFileList() == null || reportOutput.getReportFileList().isEmpty()) {
            throw new IllegalStateException("Report output not generated:");
        }
        getReportRequestService().persistReportResults(this.requestId, this.reportOutput.getOutputType(), this.reportOutput.getOutput());
    }

    private ReportRequestService getReportRequestService() {
        if(injector == null) {
            throw new IllegalStateException("Injector is not assigned");
        }

        if(reportRequestService == null) {
            this.reportRequestService = injector.getInstance(ReportRequestService.class);
        }
        return this.reportRequestService;
    }
}
