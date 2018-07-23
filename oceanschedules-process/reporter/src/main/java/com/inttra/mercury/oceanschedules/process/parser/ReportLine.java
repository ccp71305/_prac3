package com.inttra.mercury.oceanschedules.process.parser;

import java.time.LocalDateTime;

/**
 *
 *
 */
public class ReportLine {

    public static final String HEADER_STRING =
            "SCAC,PROCESSED_DATE,EDI_DATE,INTERCHANGE_ID,EDI_ID,CONVEYANCE_REFERENCE_NUMBER,RESPONSE_TYPE_CODE,VOYAGE_ERROR_COUNT,ROOT_WORKFLOW_ID,FILE_NAME,ERROR_MESSAGE";
    private final String COMMA = ",";
    private final String scac;
    private final LocalDateTime processedDate;
    private final LocalDateTime ediDate;
    private final String interchangeId;
    private final String ediId;
    private final String conveyanceReferenceNumber;
    private final String responseTypeCode;
    private final Integer voyageErrorCount;
    private final String rootWorkflowId;
    private final String fileName;
    private final String errorMessage;

    public ReportLine(String scac, LocalDateTime processedDate, LocalDateTime ediDate, String interchangeId, String ediId, String conveyanceReferenceNumber,
            String responseTypeCode, Integer voyageErrorCount, String rootWorkflowId, String fileName, String errorMessage) {
        this.scac = scac;
        this.processedDate = processedDate;
        this.ediDate = ediDate;
        this.interchangeId = interchangeId;
        this.ediId = ediId;
        this.conveyanceReferenceNumber = conveyanceReferenceNumber;
        this.responseTypeCode = responseTypeCode;
        this.voyageErrorCount = voyageErrorCount;
        this.rootWorkflowId = rootWorkflowId;
        this.fileName = fileName;
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return scac + COMMA + processedDate + COMMA + ediDate + COMMA + interchangeId + COMMA + ediId + COMMA + conveyanceReferenceNumber + COMMA +
                responseTypeCode + COMMA + voyageErrorCount + COMMA + rootWorkflowId + COMMA + fileName + COMMA + errorMessage;
    }

}
