package com.inttra.mercury.visibility.report.error.model;

import lombok.Data;

@Data
public class ErrorReportParameters {
    private String elasticSearchIndex;
    private String startDatetime;
    private String endDatetime;
    private String scacCode;
    private String ediId;
    private String emailAddress;
}
