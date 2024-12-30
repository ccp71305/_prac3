package com.inttra.mercury.txtracking.service.csv;

import com.fasterxml.jackson.databind.SequenceWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.txtracking.exception.TxTrackingException;
import com.inttra.mercury.txtracking.model.ContextForDownload;
import com.inttra.mercury.txtracking.model.GetWorkflowsResult;
import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.core.Context;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class CsvWriterService {

    public static final Map<String, String> CSV_REQUEST_BOOKING_HEADER_TO_FIELD = new LinkedHashMap<>() {{
        put("Workflow ID", "workflowId");
        put("XlogID", "xlogId");
        put("EDIID", "ediId");
        put("MftID", "mftId");
        put("Inttra Reference Number", "inttraReferenceNumber");
        put("Booker ID", "bookerId");
        put("Booker Name", "bookerName");
        put("Carrier ID", "carrierId");
        put("Carrier Name", "carrierName");
        put("Carrier Reference Number", "carrierReferenceNumber");
        put("Channel", "channel");
        put("State", "state");
        put("User", "user");
        put("ShipmentID", "shipmentId");
        put("Shipper Reference Number", "shipperReferenceNumber");
        put("Forwarders Reference Number", "forwardersReferenceNumber");
        put("Start Timestamp", "startTimestamp");
        put("Inbound S3 File Name", "inboundS3FileName");
        put("In FTP File Pickup Time", "inftpfilepickuptime");
        put("Format", "format");
        put("Ftp Carrier Delivery File Name", "ftpCarrierDeliveryFileName");
        put("Ftp Carrier Archive File Name", "ftpCarrierArchiveFileName");
        put("Ftp Carrier Delivery Drop Off", "ftpCarrierDeliveryDropOff");
        put("End Timestamp", "endTimestamp");
        put("Notify Me Emails", "notifyMeEmails");
        put("Subscription", "subscription");
        put("Subscription Emails", "subscriptionEmails");
        put("Push Notification Emails", "pushNotificationEmails");
        put("Token Errors", "tokenErrors");
        put("Business Error Emails", "businessErrorEmails");
    }};

    public static final Map<String, String> CSV_CONFIRM_BOOKING_HEADER_TO_FIELD = new LinkedHashMap<>() {{
        put("Workflow ID", "workflowId");
        put("XlogID", "xlogId");
        put("EDIID", "ediId");
        put("MftID", "mftId");
        put("Inttra Reference Number", "inttraReferenceNumber");
        put("Booker ID", "bookerId");
        put("Booker Name", "bookerName");
        put("Carrier ID", "carrierId");
        put("Carrier Name", "carrierName");
        put("Carrier Reference Number", "carrierReferenceNumber");
        put("Channel", "channel");
        put("State", "state");
        put("ShipmentID", "shipmentId");
        put("Shipper Reference Number", "shipperReferenceNumber");
        put("Forwarders Reference Number", "forwardersReferenceNumber");
        put("Start Timestamp", "startTimestamp");
        put("Inbound S3 File Name", "inboundS3FileName");
        put("In FTP File Pickup Time", "inftpfilepickuptime");
        put("Format", "format");
        put("Ftp Customer Delivery File Name", "ftpCustomerDeliveryFileName");
        put("Ftp Customer Archive File Name", "ftpCustomerArchiveFileName");
        put("Ftp Customer Delivery Drop Off", "ftpCustomerDeliveryDropOff");
        put("End Timestamp", "endTimestamp");
        put("Notify Me Emails", "notifyMeEmails");
        put("Subscription", "subscription");
        put("Subscription Emails", "subscriptionEmails");
        put("Token Errors", "tokenErrors");
        put("Business Error Emails", "businessErrorEmails");
    }};

    public static final Map<String, String> CSV_CONTAINER_EVENT_HEADER_TO_FIELD = new LinkedHashMap<>() {{
        put("Workflow ID", "workflowId");
        put("XlogID", "xlogId");
        put("Carrier SCAC", "scac");
        put("Event Status", "statusEventCode");
        put("Event Date", "statusEventDate");
        put("Event Location", "statusEventLocation");
        put("Container Number", "equipmentIdentifier");
        put("Carrier Booking Reference", "carrierBookingReference");
        put("Bill Of Lading References", "billOfLadingReferences");
        put("FTP ID", "mftId");
        put("FTP Datetime", "inftpfilepickuptime");
        put("Inbound File Name", "originalFileName");
        put("Inbound EDI Id", "ediId");
        put("Integration Profile Id", "integrationProfileId");
        put("Interchange Control Number", "interchangeControlReferenceNumber");
        put("Document Control Number", "documentControlNumber");
        put("Container Event Id", "containerEventId");
        put("Recipients", "recipients");
        put("Matched SI Transactions", "matchedSI");
        put("Matched BL Transactions", "matchedBL");
        put("Matched BK Transactions", "matchedBK");
        put("Found Matching Transactions", "foundMatchingTransactions");
        put("CE Splitter", "ce-splitter");
        put("CE Transformer", "ce-transformer");
        put("Visibility Inbound", "visibility-inbound*");
        put("Visibility Matcher", "visibility-matcher");
        put("Outbound EDI Id", "visibility-outbound.containerEventOutboundEdiId");
        put("Outbound Customer", "visibility-outbound.containerEventOutboundCustomer");
        put("Container Event Subscription", "visibility-outbound.subscriptionHashKey");
        put("Intermediate Filename", "visibility-outbound.containerEventOutboundS3FileName");
        put("Intermediate File Creation Datetime", "visibility-outbound.containerEventOutboundCreateDate");
        put("Intermediate File Status", "visibility-outbound.status");
    }};
    private static final CsvMapper CSV_MAPPER = new CsvMapper();

    @Inject
    public CsvWriterService() {
    }


    public void csvWriter(@Context HttpServletResponse response, String context, GetWorkflowsResult results) {
        try {
            PrintWriter responseWriter = response.getWriter();

            if (ContextForDownload.requestBooking.toString().equals(context)) {
                writeBooking(CSV_REQUEST_BOOKING_HEADER_TO_FIELD, responseWriter, results);
            } else if (ContextForDownload.confirmBooking.toString().equals(context)) {
                writeBooking(CSV_CONFIRM_BOOKING_HEADER_TO_FIELD, responseWriter, results);
            } else if (ContextForDownload.containerEvent.toString().equals(context)) {
                writeContainerEvent(CSV_CONTAINER_EVENT_HEADER_TO_FIELD, responseWriter, results);
            }
            responseWriter.flush();
            responseWriter.close();
        } catch (Exception e) {
            throw new TxTrackingException(e);
        }
    }

    // Not working
    private void writeBooking(Map<String, String> headerToField, PrintWriter responseWriter,  GetWorkflowsResult results) throws IOException {
        String[] headers = headerToField.keySet().toArray(new String[0]);
        SequenceWriter sequenceWriter = CSV_MAPPER.writer()
                    .writeValues(responseWriter);
        sequenceWriter.write(headers);
        if (results != null && results.getWorkflows() != null ) {
            for (Map<String, Object> workflow : (List<Map<String, Object>>) results.getWorkflows()) {
                List<String> output = headerToField.values()
                        .stream()
                        .map(key -> Strings.nullToEmpty((String) workflow.get(key)))
                        .collect(Collectors.toList());
                sequenceWriter.write(output);
            }
        }
    }

    //TODO: Try to generalize with writeBooking
    private void writeContainerEvent(Map<String, String> headerToField,  PrintWriter responseWriter, GetWorkflowsResult results) throws IOException {
        String[] headers = headerToField.keySet().toArray(new String[0]);
        SequenceWriter sequenceWriter = CSV_MAPPER.writer()
                .writeValues(responseWriter);
        sequenceWriter.write(headers);
        if (results != null && results.getWorkflows() != null ) {
            for (Map<String, Object> workflow : (List<Map<String, Object>>)results.getWorkflows()) {
                // find Visibility Inbound Status
                String inboundStatus = "";
                String ceTransformerStatus = "";
                if (workflow.get("visibility-inbound") != null) {
                    Map<String, String> componentDetails = (Map<String, String>) workflow.get("visibility-inbound");
                    inboundStatus = componentDetails.get("status");
                }
                if (workflow.get("ce-transformer") != null) {
                    Map<String, String> componentDetails = (Map<String, String>) workflow.get("ce-transformer");
                    ceTransformerStatus = componentDetails.get("status");
                }

                List<String> output = List.of(
                        Strings.nullToEmpty((String)workflow.get("workflowId")),
                        Strings.nullToEmpty((String)workflow.get("xlogId")),
                        Strings.nullToEmpty((String)workflow.get("scac")),
                        Strings.nullToEmpty((String)workflow.get("statusEventCode")),
                        Strings.nullToEmpty((String)workflow.get("statusEventDate")),
                        Strings.nullToEmpty((String)workflow.get("statusEventLocation")),
                        Strings.nullToEmpty((String)workflow.get("equipmentIdentifier")),
                        Strings.nullToEmpty((String)workflow.get("carrierBookingReference")),
                        Strings.nullToEmpty((String)workflow.get("billOfLadingReferences")),
                        Strings.nullToEmpty((String)workflow.get("mftId")),
                        Strings.nullToEmpty((String)workflow.get("inftpfilepickuptime")),
                        Strings.nullToEmpty((String)workflow.get("originalFileName")),
                        Strings.nullToEmpty((String)workflow.get("ediId")),
                        Strings.nullToEmpty((String)workflow.get( "integrationProfileId")),
                        Strings.nullToEmpty((String)workflow.get( "interchangeControlReferenceNumber")),
                        Strings.nullToEmpty((String)workflow.get( "documentControlNumber")),
                        Strings.nullToEmpty((String)workflow.get( "containerEventId")),
                        Strings.nullToEmpty((String)workflow.get( "recipients")),
                        Strings.nullToEmpty((String)workflow.get( "matchedSI")),
                        Strings.nullToEmpty((String)workflow.get( "matchedBL")),
                        Strings.nullToEmpty((String)workflow.get("matchedBK")),
                        Strings.nullToEmpty((String)workflow.get( "foundMatchingTransactions")),
                        Strings.nullToEmpty((String)workflow.get( "ce-splitter")),
                        ceTransformerStatus,
                        inboundStatus,
                        Strings.nullToEmpty((String)workflow.get("visibility-matcher"))
                );
                Collection<Map<String, String>> visibilityOutboundList = (Collection<Map<String, String>>)workflow.get("visibility-outbound");
                if (visibilityOutboundList != null) {
                    for (Map<String, String> visibilityOutbound: visibilityOutboundList) {
                        List<String> outputWithOutbound = new ArrayList<>(output);
                        outputWithOutbound.add(Strings.nullToEmpty(visibilityOutbound.get("containerEventOutboundEdiId")));
                        outputWithOutbound.add(Strings.nullToEmpty(visibilityOutbound.get("containerEventOutboundCustomer")));
                        outputWithOutbound.add(Strings.nullToEmpty(visibilityOutbound.get("subscriptionHashKey")));
                        outputWithOutbound.add(Strings.nullToEmpty(visibilityOutbound.get("containerEventOutboundS3FileName")));
                        outputWithOutbound.add(Strings.nullToEmpty(visibilityOutbound.get("containerEventOutboundCreateDate")));
                        outputWithOutbound.add(Strings.nullToEmpty(visibilityOutbound.get("status")));
                        sequenceWriter.write(outputWithOutbound);
                    }
                } else {
                    sequenceWriter.write(output);
                }
            }
        }
    }

}
