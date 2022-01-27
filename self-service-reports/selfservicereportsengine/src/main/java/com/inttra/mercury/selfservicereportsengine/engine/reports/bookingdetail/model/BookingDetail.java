package com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.google.common.base.Strings;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.Column;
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

    private String inTransit;

    private String bookingId;

    private String version_id;

    private int totalRevisions;

    @Column(index = 0)
    private String status;

    @Column(index = 1)
    private String carrierName;

    @Column(index = 2)
    private String carrierId;

    @Column(index = 3)
    private String carrierReferences;

    @Column(index = 4)
    private String blReferences;

    @Column(index = 5)
    private String moveType;

    @Column(index = 6)
    private String plorLocation;

    @Column(index = 7)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date plorETD;

    @Column(index = 8)
    private String polLocation;

    @Column(index = 9)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date polETD;

    @Column(index = 10)
    private String podLocation;

    @Column(index = 11)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date podETA;

    @Column(index = 12)
    private String plodLocation;

    @Column(index = 13)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date plodETA;

    @Column(index = 14)
    private String containerProfileCode;

    @Column(index = 15)
    private String containerType;

    @Column(index = 16)
    private String containerNumber;
/*
    Removed temp for performance issues. Will be added when resolved
    @Column(index = 18)
    private String lastEventVessel;

    @Column(index = 19)
    private String lastEventVoyage;

    @Column(index = 20)
    private String lastReportedEvent;

    @Column(index = 21)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastReportedEventDate;

    @Column(index = 22)
    private String lastReportedEventLocation;

 */

    @Column(index = 17)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date firstRevisionDate;

    @Column(index = 18)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date firstConfirmationDate;

    @Column(index = 19)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastConfirmationDate;

    @Column(index = 20)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date revisionDate;

    @Column(index = 21)
    private String inttraReferenceNumber;

    @Column(index = 22)
    private String forwarderReferences;

    @Column(index = 23)
    private String purchaseOrderReferences;

    @Column(index = 24)
    private String contractNumbers;

    @Column(index = 25)
    private String tariffNumbers;

    @Column(index = 26)
    private String contractPartyReferences;

    @Column(index = 27)
    private String consigneeReferences;

    @Column(index = 28)
    private String bookerName;

    @Column(index = 29)
    private String bookerCompanyId;

    @Column(index = 30)
    private String shipperName;

    @Column(index = 31)
    private String shipperCompanyId;

    @Column(index = 32)
    private String consigneeName;

    @Column(index = 33)
    private String consigneeCompanyId;

    @Column(index = 34)
    private String contractPartyName;

    @Column(index = 35)
    private String contractPartyCompanyId;

    @Column(index = 36)
    private String mainNotifyPartyName;

    @Column(index = 37)
    private String mainNotifyPartyCompanyId;

    @Column(index = 38)
    private String additionalNotifyParty1Name;

    @Column(index = 39)
    private String additionalNotifyParty1CompanyId;

    @Column(index = 40)
    private String additionalNotifyParty2Name;

    @Column(index = 41)
    private String additionalNotifyParty2CompanyId;

    @Column(index = 42)
    private String forwarderName;

    @Column(index = 43)
    private String forwarderCompanyId;

    @Column(index = 44)
    private String bookingType;

    private int totalContainerCount;

    private String cargoDescription;

    private String reeferShipment;

    private String hazmatShipment;

    private String shipperReferenceNumbers;

    private String customerShipmentId;

    private String childBookingNumbers;

    @Column(index = 45)
    private String carrierComments;


    // Agg fields
    private String bk_parties;
    private String bk_references;

}
