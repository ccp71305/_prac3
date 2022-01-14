package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class BookingDetail {

    private String bookingId;
    private String version_id;
    private int totalRevisions;
    private String status;
    private String carrierId;
    private String carrierName;
    private String carrierReferences;
    private String blReferences;
    private String moveType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date plorETD;
    private String plorLocation;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date polETD;
    private String polLocation;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date podETA;
    private String podLocation;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date plodETA;
    private String plodLocation;

    private String containerProfileCode;
    private String containerType;
    private String containerNumber;
    private String lastEventVessel;
    private String lastEventVoyage;
    private String lastReportedEvent;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastReportedEventDate;

    private String lastReportedEventLocation;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date firstRevisionDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date firstConfirmationDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastConfirmationDate;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date revisionDate;

    private String inttraReferenceNumber;
    private String forwarderReferences;
    private String purchaseOrderReferences;
    private String contractNumbers;
    private String tariffNumbers;
    private String contractPartyReferences;
    private String consigneeReferences;
    private String bookerName;
    private String bookerCompanyId;
    private String shipperName;
    private String shipperCompanyId;
    private String consigneeName;
    private String consigneeCompanyId;
    private String contractPartyName;
    private String contractPartyCompanyId;
    private String mainNotifyPartyName;
    private String mainNotifyPartyCompanyId;
    private String additionalNotifyParty1Name;
    private String additionalNotifyParty1CompanyId;
    private String additionalNotifyParty2Name;
    private String additionalNotifyParty2CompanyId;
    private String forwarderName;
    private String forwarderCompanyId;
    private String bookingType;

    private int totalContainerCount;
    private String cargoDescription;
    private String reeferShipment;
    private String hazmatShipment;
    private String shipperReferenceNumbers;
    private String customerShipmentId;
    private String childBookingNumbers;


    // BK3 CLOB JSON parameters
    private String references;
    private String transportLegs;
    private String packages;
    private String parties;















}
