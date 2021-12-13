package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WorkflowForBooking {

    public static final String REQUEST_BOOKING = "requestBooking";
    public static final String CONFIRM_BOOKING = "confirmBooking";

    public static final String[] csvRequestBookingHeader = {"Workflow ID", "XlogID", "EDIID", "MftID", "Inttra Reference Number", "Booker ID",
            "Booker Name", "Carrier ID", "Carrier Name", "Carrier Reference Number", "Channel", "State", "User", "ShipmentID",
            "Shipper Reference Number", "Forwarders Reference Number", "Start Timestamp", "Inbound S3 File Name", "In FTP File Pickup Time",
            "Format", "Ftp Carrier Delivery File Name", "Ftp Carrier Archive File Name", "Ftp Carrier Delivery Drop Off", "End Timestamp",
            "Notify Me Emails", "Subscription", "Subscription Emails", "Push Notification Emails", "Token Errors", "Business Error Emails" };

    public static final String[] nameMappingForRequestBooking = {"workflowId","xlogId", "ediId", "mftId", "inttraReferenceNumber", "bookerId",
            "bookerName", "carrierId", "carrierName", "carrierReferenceNumber", "channel", "state", "user", "shipmentId",
            "shipperReferenceNumber", "forwardersReferenceNumber", "startTimestamp", "inboundS3FileName", "inftpfilepickuptime","format",
            "ftpCarrierDeliveryFileName", "ftpCarrierArchiveFileName", "ftpCarrierDeliveryDropOff", "endTimestamp", "notifyMeEmails",
            "subscription", "subscriptionEmails", "pushNotificationEmails", "tokenErrors", "businessErrorEmails"};

    public static final String[] csvConfirmBookingHeader = {"Workflow ID", "XlogID", "EDIID", "MftID", "Inttra Reference Number", "Booker ID",
            "Booker Name", "Carrier ID", "Carrier Name", "Carrier Reference Number", "Channel", "State", "ShipmentID",
            "Shipper Reference Number", "Forwarders Reference Number", "Start Timestamp", "Inbound S3 File Name", "In FTP File Pickup Time",
            "Format", "Ftp Customer Delivery File Name", "Ftp Customer Archive File Name", "Ftp Customer Delivery Drop Off", "End Timestamp",
            "Notify Me Emails", "Subscription", "Subscription Emails", "Token Errors", "Business Error Emails" };

    public static final String[] nameMappingForConfirmBooking = {"workflowId","xlogId", "ediId", "mftId", "inttraReferenceNumber", "bookerId",
            "bookerName", "carrierId", "carrierName", "carrierReferenceNumber", "channel", "state", "shipmentId",
            "shipperReferenceNumber", "forwardersReferenceNumber", "startTimestamp", "inboundS3FileName", "inftpfilepickuptime","format",
            "ftpCustomerDeliveryFileName", "ftpCustomerArchiveFileName", "ftpCustomerDeliveryDropOff", "endTimestamp", "notifyMeEmails",
            "subscription", "subscriptionEmails", "tokenErrors", "businessErrorEmails"};


    private String workflowId;
    private String xlogId;
    private String ediId;
    private String mftId;
    private String inttraReferenceNumber;
    private String bookerId;
    private String bookerName;
    private String carrierId;
    private String carrierName;
    private String carrierReferenceNumber;
    private String channel;
    private String state;
    private String user;
    private String shipmentId;
    private String shipperReferenceNumber;
    private String forwardersReferenceNumber;
    private String startTimestamp;
    private String inboundS3FileName;
    private String inftpfilepickuptime;
    private String format;
    private String ftpCarrierDeliveryFileName;
    private String ftpCarrierArchiveFileName;
    private String ftpCarrierDeliveryDropOff;
    private String ftpCustomerDeliveryFileName;
    private String ftpCustomerArchiveFileName;
    private String ftpCustomerDeliveryDropOff;
    private String endTimestamp;
    private String notifyMeEmails;
    private String subscription;
    private String subscriptionEmails;
    private String pushNotificationEmails;
    private String tokenErrors;
    private String businessErrorEmails;
}
