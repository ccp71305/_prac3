package com.inttra.mercury.sifeed.util;

import lombok.Data;

/**
 * Additional data elements required for reporting
 * Required by data migration team
 */
@Data
public class CSIReportDetails {
    private String dataSource;
    private String shipmentId;
    private String issueDatetime;
    private String issueDatetimeFormat;
    private String routingInstructions;
    private String creationMethod;
    private String transactionVersion;
    private String productVersion;
    private String transactionFormat;
    private String transactionFormatVersion;
    private CSISubscriptionDetail csiSubscriptionDetail;

}
