package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import java.util.List;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WorkflowForContainerEvent {

    public static final String[] CSV_CONTAINER_EVENT = {"Workflow ID", "XlogID", "Carrier SCAC", "Event Status",
            "Event Date", "Event Location", "Container Number", "Carrier Booking Reference", "Bill Of Lading References",
            "FTP ID", "FTP Datetime", "Inbound File Name", "Inbound EDI Id", "Integration Profile Id", "Interchange Control Number",
            "Document Control Number", "Container Event Id", "Recipients", "Matched SI Transactions", "Matched BL Transactions",
            "Matched BK Transactions", "Found Matching Transactions","CE Splitter", "CE Transformer", "Visibility Inbound",
            "Visibility Matcher", "Outbound EDI Id", "Outbound Customer", "Subscription", "Outbound Filename",
            "Creation Datetime", "Outbound Status"};

    public static final String[] NAME_MAPPING_FOR_CONTAINER_EVENT = {"workflowId", "xlogId", "scac", "statusEventCode",
            "statusEventDate", "statusEventLocation", "equipmentIdentifier", "carrierBookingReference", "billOfLadingReferences",
            "mftId", "inftpfilepickuptime", "originalFileName", "ediId", "integrationProfileId", "interchangeControlReferenceNumber",
            "documentControlNumber", "containerEventId", "recipients", "matchedSI", "matchedBL", "matchedBK", "foundMatchingTransactions",
            "ceSplitter", "ceTransformer", "visibilityInbound", "visibilityMatcher", "visibilityOutbound",
            "visibilityOutbound", "visibilityOutbound", "visibilityOutbound", "visibilityOutbound", "visibilityOutbound"};


    private String workflowId;
    private String xlogId;
    private String ediId;
    private String mftId;
    private String scac;
    private String statusEventCode;
    private String statusEventDate;
    private String statusEventLocation;
    private String equipmentIdentifier;
    private String carrierBookingReference;
    private String billOfLadingReferences;
    private String inftpfilepickuptime;
    private String originalFileName;
    private String integrationProfileId;
    private String interchangeControlReferenceNumber;
    private String documentControlNumber;
    private String containerEventId;
    private String recipients;
    private String matchedSI;
    private String matchedBL;
    private String matchedBK;
    private String foundMatchingTransactions;
    private String ceSplitter;
    private String ceTransformer;
    private String visibilityInbound;
    private String visibilityMatcher;
    private List<VisibilityOutbound> visibilityOutbound;
}
