package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model;

import com.fasterxml.jackson.annotation.JsonFormat;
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

    @Column(index = 0)
    private String inTransit;

    private String bookingId;

    private String version_id;

    private int totalRevisions;

    @Column(index = 1)
    private String status;

    @Column(index = 2)
    private String carrierName;

    @Column(index = 3)
    private String carrierId;

    @Column(index = 4)
    private String carrierReferences;

    @Column(index = 5)
    private String blReferences;

    @Column(index = 6)
    private String moveType;

    @Column(index = 7)
    private String plorLocation;

    @Column(index = 8)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date plorETD;

    @Column(index = 9)
    private String polLocation;

    @Column(index = 10)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date polETD;

    @Column(index = 11)
    private String podLocation;

    @Column(index = 12)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date podETA;

    @Column(index = 13)
    private String plodLocation;

    @Column(index = 14)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date plodETA;

    @Column(index = 15)
    private String containerProfileCode;

    @Column(index = 16)
    private String containerType;

    @Column(index = 17)
    private String containerNumber;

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

    @Column(index = 23)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date firstRevisionDate;

    @Column(index = 24)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date firstConfirmationDate;

    @Column(index = 25)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastConfirmationDate;

    @Column(index = 26)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date revisionDate;

    @Column(index = 27)
    private String inttraReferenceNumber;

    @Column(index = 28)
    private String forwarderReferences;

    @Column(index = 29)
    private String purchaseOrderReferences;

    @Column(index = 30)
    private String contractNumbers;

    @Column(index = 31)
    private String tariffNumbers;

    @Column(index = 32)
    private String contractPartyReferences;

    @Column(index = 33)
    private String consigneeReferences;

    @Column(index = 34)
    private String bookerName;

    @Column(index = 35)
    private String bookerCompanyId;

    @Column(index = 36)
    private String shipperName;

    @Column(index = 37)
    private String shipperCompanyId;

    @Column(index = 38)
    private String consigneeName;

    @Column(index = 39)
    private String consigneeCompanyId;

    @Column(index = 40)
    private String contractPartyName;

    @Column(index = 41)
    private String contractPartyCompanyId;

    @Column(index = 42)
    private String mainNotifyPartyName;

    @Column(index = 43)
    private String mainNotifyPartyCompanyId;

    @Column(index = 44)
    private String additionalNotifyParty1Name;

    @Column(index = 45)
    private String additionalNotifyParty1CompanyId;

    @Column(index = 46)
    private String additionalNotifyParty2Name;

    @Column(index = 47)
    private String additionalNotifyParty2CompanyId;

    @Column(index = 48)
    private String forwarderName;

    @Column(index = 49)
    private String forwarderCompanyId;

    @Column(index = 50)
    private String bookingType;

    private int totalContainerCount;

    private String cargoDescription;

    private String reeferShipment;

    private String hazmatShipment;

    private String shipperReferenceNumbers;

    private String customerShipmentId;

    private String childBookingNumbers;

    @Column(index = 51)
    private String carrierComments;


    // Agg fields
    private String bk_parties;
    private String bk_references;
    private String bk_transportlegs;
    private String bk_packages;
    private String bk_comments;

}
