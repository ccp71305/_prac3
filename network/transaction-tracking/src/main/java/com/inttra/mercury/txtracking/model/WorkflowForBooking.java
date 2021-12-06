package com.inttra.mercury.txtracking.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WorkflowForBooking {

    public static final String[] csvHeader = {"Workflow ID", "Booker ID", "Booker Name", "Booking ID", "Carrier ID", "Carrier Name",
            "Carrier Reference Number", "Channel", "Context", "Direction", "Format", "Ftp Delivery File Name",
            "Inttra Reference Number", "Notify Me Emails", "State", "Subscription", "Subscription Emails", "User" };

    public static final String[] nameMapping = {"workflowId", "bookerId", "bookerName", "bookingId", "carrierId", "carrierName",
            "carrierReferenceNumber", "channel", "context", "direction", "format", "ftpDeliveryFileName",
            "inttraReferenceNumber", "notifyMeEmails", "state", "subscription", "subscriptionEmails", "user"};

    private String workflowId;
    private String bookerId;
    private String bookerName;
    private String bookingId;
    private String carrierId;
    private String carrierName;
    private String carrierReferenceNumber;
    private String channel;
    private String context;
    private String direction;
    private String format;
    private String ftpDeliveryFileName;
    private String inttraReferenceNumber;
    private String notifyMeEmails;
    private String state;
    private String subscription;
    private String subscriptionEmails;
    private String user;
}
