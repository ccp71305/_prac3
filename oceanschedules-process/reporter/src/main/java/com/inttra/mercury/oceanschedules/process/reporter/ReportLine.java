package com.inttra.mercury.oceanschedules.process.reporter;

import java.time.LocalDateTime;

/**
 *
 *
 */
public class ReportLine {

    public static final String HEADER_STRING =
            "CARRIER_NAME,PROCESSED_DATE,EDI_DATE,INTERCHANGE_ID,CONVEYANCE_REFERENCE_NUMBER,RESPONSE_TYPE_CODE,VOYAGE_ERROR_COUNT,ERROR_MESSAGE";
    private final String carrierName;
    private final LocalDateTime processedDate;
    private final LocalDateTime ediDate;
    private final Integer interchangeId;
    private final String conveyanceReferenceNumber;
    private final String responseTypeCode;
    private final Integer voyageErrorCount;
    private final String errorMessage;

    public ReportLine(String carrierName, LocalDateTime processedDate, LocalDateTime ediDate, Integer interchangeId, String conveyanceReferenceNumber,
            String responseTypeCode, Integer voyageErrorCount, String errorMessage) {
        this.carrierName = carrierName;
        this.processedDate = processedDate;
        this.ediDate = ediDate;
        this.interchangeId = interchangeId;
        this.conveyanceReferenceNumber = conveyanceReferenceNumber;
        this.responseTypeCode = responseTypeCode;
        this.voyageErrorCount = voyageErrorCount;
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return carrierName + "," + processedDate + "," + ediDate + "," + interchangeId + "," + interchangeId + "," + conveyanceReferenceNumber + "," +
                responseTypeCode + "," + voyageErrorCount + "," + errorMessage;
    }

}
