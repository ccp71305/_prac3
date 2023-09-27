package com.inttra.mercury.selfservicereportsengine.engine.services;

import com.inttra.mercury.email.model.EmailParams;
import com.inttra.mercury.email.service.EmailSender;
import com.inttra.mercury.networkservices.blacklistemail.BlacklistEmailService;
import com.inttra.mercury.selfservicereportsengine.engine.common.Parameter;
import com.inttra.mercury.selfservicereportsengine.engine.enums.EmailType;
import com.inttra.mercury.selfservicereportsengine.engine.model.DisplayParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportOutput;
import com.inttra.mercury.selfservicereportsengine.engine.model.ReportRequest;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameter;
import com.inttra.mercury.selfservicereportsengine.engine.model.RequestParameters;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.ResultSheet;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.DEFAULT_DATE_FORMATTER;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.ERROR_TEXT_MAX_LENGTH;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.PARAMETERS_SHEET_INITIAL_OFFSET;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.PARAMETER_SHEET_NAME;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REQUEST_ERROR_LOG_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REQUEST_LOG_FORMAT;
import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REQUEST_LOG_FORMAT_WITH_TIME;


@Slf4j
public abstract class Report implements AutoCloseable {

    protected ReportRequestService reportRequestService;

    protected RequestParameters requestParameters;

    @Getter
    private List<DisplayParameter> displayParameterList;

    @Getter
    @Setter
    private ReportOutput reportOutput = new ReportOutput();

    @Getter
    private long requestId;

    @Getter
    private ReportRequest reportRequest;

    @Getter
    private Date startDateTime;

    @Getter
    private Date endDateTime;

    protected int revisionBatchSize;

    protected EmailSender emailSender;

    protected BlacklistEmailService blacklistEmailService;

    public Report(ReportRequestService reportRequestService,
                  Integer revisionBatchSize,
                  EmailSender emailSender,
                  BlacklistEmailService blacklistEmailService) {
        this.reportRequestService = reportRequestService;
        this.revisionBatchSize = (revisionBatchSize == null || revisionBatchSize <= 0 ) ? 25 : revisionBatchSize;
        this.emailSender = emailSender;
        this.blacklistEmailService = blacklistEmailService;
    }

    protected abstract Report getNewInstance();

    public void createReport(ReportRequest reportRequest) {
        this.requestId = reportRequest.getRequestId();
        this.reportRequest = reportRequest;
        this.displayParameterList = new ArrayList<>();
        Instant reportProcessingStart = Instant.now();
        Instant tempInstance = null;
        try {
            log.info(String.format(REQUEST_LOG_FORMAT, this.requestId, "Started"));
            // Validate dependencies
            validateReportDependencies();

            this.startDateTime = new Date();
            displayParameterList.add(DisplayParameter.builder().name("ReportID").value(String.valueOf(this.requestId)).build());
            displayParameterList.add(DisplayParameter.builder().name("Report Start time").value(DEFAULT_DATE_FORMATTER.format(startDateTime)).build());

            this.reportRequestService.updateStatusToBeginProcessing(this.requestId);

            this.requestParameters = this.reportRequestService.getRequestParameters(this.requestId);

            // build display params
            if(this.requestParameters.getRequestParameterList() != null) {
                this.displayParameterList.addAll(this.requestParameters.getRequestParameterList().stream()
                        // for auto bk reminder two fields dont have display name. they are not used in the param sheet either.
                        .filter(requestParameter -> StringUtils.isNotBlank(requestParameter.getDisplayName()))
                        .map(requestParameter ->
                                DisplayParameter.builder().name(requestParameter.getDisplayName())
                                        .value(requestParameter.getDisplayValue()).build())
                        .collect(Collectors.toList()));
            }

            // Set OutputType
            this.reportOutput.setZippedOutput(this.requestParameters.getBool(Parameter.ZIP_OUTPUT));

            tempInstance = Instant.now();
            preExecute();
            log.info(String.format(REQUEST_LOG_FORMAT_WITH_TIME, this.requestId, "'Pre-Execute' completed", Duration.between(tempInstance, Instant.now()).toMillis()));

            tempInstance = Instant.now();
            execute();
            log.info(String.format(REQUEST_LOG_FORMAT_WITH_TIME, this.requestId, "'Execute' Completed.", Duration.between(tempInstance, Instant.now()).toMillis()));

            this.endDateTime = new Date();
            displayParameterList.add(DisplayParameter.builder().name("Report End time").value(DEFAULT_DATE_FORMATTER.format(endDateTime)).build());

            tempInstance = Instant.now();
            postExecute();
            log.info(String.format(REQUEST_LOG_FORMAT_WITH_TIME, this.requestId, "'Post-Execute' Completed.", Duration.between(tempInstance, Instant.now()).toMillis()));

            persistOutput();
            this.reportRequestService.updateStatusToEndProcessing(this.requestId);
            //ION-2207 - FOR REPORT TO BE AVAILABLE EVEN WHEN MAIL SEND FACES ANY ISSUE.
            try {
                tempInstance = Instant.now();
                createAndSendEmail(reportRequest);
                log.info(String.format(REQUEST_LOG_FORMAT_WITH_TIME, this.requestId, "Notification sent.", Duration.between(tempInstance, Instant.now()).toMillis()));
            }catch (Exception e){
                log.error("Email send failed for reportId "+this.requestId+ " with error ",e);
                String errorMessage = e.getMessage().length() > ERROR_TEXT_MAX_LENGTH ? e.getMessage().substring(0, ERROR_TEXT_MAX_LENGTH) : e.getMessage();
                this.reportRequestService.logDBError(this.requestId, "Email send Error:"+errorMessage);
            }
            log.info(String.format(REQUEST_LOG_FORMAT_WITH_TIME, this.requestId, "Report Generated.", Duration.between(reportProcessingStart, Instant.now()).toMillis()));

        }
        catch (Exception ex) {
            try {
                this.reportRequestService.updateStatusToErrored(this.requestId);
                String errorMessage = ex.getMessage().length() > ERROR_TEXT_MAX_LENGTH ? ex.getMessage().substring(0, ERROR_TEXT_MAX_LENGTH) : ex.getMessage();
                this.reportRequestService.logDBError(this.requestId, errorMessage);
            }
            catch (Exception ex2) {
                log.error(String.format(REQUEST_ERROR_LOG_FORMAT, this.requestId, "Error : "), ex2);
            }
            this.endDateTime = new Date();
            log.error(String.format(REQUEST_ERROR_LOG_FORMAT, this.requestId, ex.getMessage()), ex);
        }
    }


    private void persistOutput() {
        if(reportOutput == null || reportOutput.getReportFileList() == null || reportOutput.getReportFileList().isEmpty()) {
            throw new IllegalStateException("Report output not generated:");
        }
        this.reportRequestService.persistReportResults(this.requestId, this.reportOutput.getOutputType(), this.reportOutput.getOutput());
    }

    protected ResultSheet getParameterSheet() {
        return ResultSheet.builder()
                .name(PARAMETER_SHEET_NAME)
                .rowsOffSet(PARAMETERS_SHEET_INITIAL_OFFSET)
                .results(Arrays.asList(this.getDisplayParameterList().toArray()))
                .headerClass(DisplayParameter.class)
                .build();
    }

    /**
     * identifies the type of email and builds the variables map required
     * for creating the email
     * Triggers the email flow based on email type
     * @param reportRequest
     */
    private void createAndSendEmail(ReportRequest reportRequest) {
        EmailType emailType = getEmailType();
            //default - email retrieved from report request userid - users contact email
            List<String> emailAddress = Arrays.asList(reportRequest.getEmailAddress());

            //if the report request is from  scheduled run - created from a template
            if(reportRequest.getCreatedFromTemplate()!=null){
                //get the override emails if any
                String emailOverrides = this.reportRequestService.getEmailOverrides(reportRequest.getCreatedFromTemplate());
                if(StringUtils.isNotBlank(emailOverrides)) {
                    emailAddress = Stream.of(emailOverrides.split(","))
                            .collect(Collectors.toList());
                }
            }
            //email address is either contact email or email override
            if(CollectionUtils.isNotEmpty(emailAddress)) {
                //check if the emails are blacklisted or not
                Set<String> validEmails = blacklistEmailService.validate(emailAddress);

                //if valid emails are present then build the email variables map and send mail
                if(CollectionUtils.isNotEmpty(validEmails)) {
                    EmailParams emailParams = EmailParams.builder().
                            emailAddress(validEmails).
                            creatorName(reportRequest.getRequestedByCompanyName()).
                            userId(reportRequest.getUserId()).
                            attachmentContent(this.reportOutput.getOutput()).
                            attachmentType(reportOutput.getOutputType()).
                            preferredLanguage("en").build();
                    emailSender.sendEmail(buildEmailVariables(emailParams),emailType.getTemplateName(),new ArrayList<>(validEmails));
                }else{
                    log.error("No valid emails available.Notification email will not be sent");
                }
            }else{
                log.error("No email address found and no override provided. Notification email will not be sent");
            }
    }

    protected abstract void validateReportDependencies();

    protected abstract void preExecute();

    protected abstract void execute();

    protected abstract void postExecute();

    /**
     * Implemented in all report implementations
     * Returns the type of email to be sent
     * Email variables are built based on this value
     * @return
     */
    public abstract EmailType getEmailType();

    public abstract Map<String, Object> buildEmailVariables(EmailParams emailParams);

    /**
     * Close all the objects generated/populated to store report related details
     * @throws Exception
     */
    public abstract void close() throws Exception;


    /**
     * To find a param from the request parameter list
     * with the keyname provided
     * @param key
     * @return
     */
    public RequestParameter findParam(String key) {
        return this.requestParameters.getRequestParameterList().stream()
                .filter(requestParameter -> requestParameter.getName().equals(key))
                .findAny().orElse(RequestParameter.builder().displayValue("").value("").build());
    }



}
