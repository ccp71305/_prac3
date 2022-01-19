package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.google.inject.Injector;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.utils.S3Service;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;

import java.io.InputStream;
import java.util.List;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REQUEST_ERROR_LOG_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REQUEST_LOG_FORMAT;

@Slf4j
public abstract class Report {

    protected ReportRequestService reportRequestService;

    protected RequestParameters requestParameters;

    @Getter
    @Setter
    private ReportOutput reportOutput = new ReportOutput();

    @Getter
    private long requestId;

    @Getter
    private ReportRequest reportRequest;

    private S3Service s3Service;

    public Report(ReportRequestService reportRequestService, S3Service s3Service) {
        this.reportRequestService = reportRequestService;
        this.s3Service = s3Service;
    }

    public void createReport(ReportRequest reportRequest) {
        this.requestId = reportRequest.getRequestId();
        this.reportRequest = reportRequest;

        try {
            log.info(String.format(REQUEST_LOG_FORMAT, this.requestId, "Started"));
            DateTime startDateTime = DateTime.now();

            this.reportRequestService.updateStatusToBeginProcessing(this.requestId);
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "Status updated to BEGIN_PROCESSING"));

            this.requestParameters = this.reportRequestService.getRequestParameters(this.requestId);
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "Parameters fetched."));

            // Set OutputType
            this.reportOutput.setZippedOutput(this.requestParameters.getBool(Parameter.ZIP_OUTPUT));
            log.info(String.format(REQUEST_LOG_FORMAT, this.requestId, "Set OutputType - " + this.reportOutput.getOutputType()));

            preExecute();
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "'Pre-Execute' completed"));

            execute();
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "'Execute' Completed."));

            postExecute();
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "'Post-Execute' Completed."));

            persistOutput();
            log.debug(String.format(REQUEST_LOG_FORMAT, this.requestId, "'Results Persisted."));

            this.reportRequestService.updateStatusToEndProcessing(this.requestId);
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
        this.reportRequestService.persistReportResults(this.requestId, this.reportOutput.getOutputType(), this.reportOutput.getOutput());
    }

    protected InputStream getTemplate(String bucketName, String fileKey) {
        return s3Service.getFile(bucketName, fileKey);
    }

}
