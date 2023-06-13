package com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.Column;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.GroupHeader;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.GroupHeaders;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Booking detail Model class representing all the field (Some extra too)
 * for "Detail" Excel Sheet
 *  @GroupHeader -> represents the Grouped/Merged Columns Header definition.
 */

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@GroupHeaders(value = {
        @GroupHeader(rowIndex = 0, title = "SOURCE: BOOKING", mergeCells = true, mergeCellsStartAt = "A1", mergeCellsEndAt = "O1"),
        @GroupHeader(rowIndex = 0, title = "SOURCE: CONTAINER EVENTS", mergeCells = true, mergeCellsStartAt = "P1", mergeCellsEndAt = "X1"),
        @GroupHeader(rowIndex = 0, title = "SOURCE: BOOKING", mergeCells = true, mergeCellsStartAt = "Y1", mergeCellsEndAt = "BA1")
})
public class BookingDetail {

    @Column(index = 0, header = "In Transit", columnWidth = 10)
    private String inTransit;

    private String bookingId;

    private String version_id;

    private int totalRevisions;

    @Column(index = 1, header = "Booking Status")
    private String status;

    @Column(index = 2, header = "Carrier Name", columnWidth = 30)
    private String carrierName;

    @Column(index = 3, header = "Carrier ID", columnWidth = 20)
    private String carrierId;

    @Column(index = 4, header = "Carrier Booking Number")
    private String carrierReferences;

    @Column(index = 5, header = "Bill of Lading Number")
    private String blReferences;

    @Column(index = 6, header = "Move Type", columnWidth = 35)
    private String moveType;

    @Column(index = 7, header = "Place of Carrier Receipt (PLOR)", columnWidth = 35)
    private String plorLocation;

    @Column(index = 8, header = "Earliest/Estimated Departure Date (PLOR)", columnWidth = 45)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date plorETD;

    @Column(index = 9, header = "First Port of Load (POL)", columnWidth = 35)
    private String polLocation;

    @Column(index = 10, header = "Estimated Departure Date (POL)", columnWidth = 35)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date polETD;

    @Column(index = 11, header = "Port of Discharge (POD)", columnWidth = 35)
    private String podLocation;

    @Column(index = 12, header = "Estimated Arrival Date (POD)", columnWidth = 35)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date podETA;

    @Column(index = 13, header = "Place of Carrier Delivery (PLOD)", columnWidth = 35)
    private String plodLocation;

    @Column(index = 14, header = "Latest/Estimated Delivery Date", columnWidth = 35)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date plodETA;

    @Column(index = 15, header = "Container Size/Type Code", columnWidth = 25)
    private String containerProfileCode;

    @Column(index = 16, header = "Container Size/Type Desc", columnWidth = 35)
    private String containerType;

    @Column(index = 17, header = "Container Number", columnWidth = 25)
    private String containerNumber;

    @Column(index = 18, header = "Latest Event Vessel", columnWidth = 25)
    private String lastEventVessel;

    @Column(index = 19, header = "Latest Event Voyage", columnWidth = 25)
    private String lastEventVoyage;

    @Column(index = 20, header = "Last Reported Event", columnWidth = 25)
    private String lastReportedEvent;

    @Column(index = 21, header = "Event Code", columnWidth = 25)
    private String latestEventCode;

    @Column(index = 22, header = "Last Reported Event Date", columnWidth = 25)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastReportedEventDate;

    @Column(index = 23, header = "Last Reported Event Location", columnWidth = 35)
    private String lastReportedEventLocation;

    @Column(index = 24, header = "First Requested Date", columnWidth = 25)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date firstRevisionDate;

    @Column(index = 25, header = "First Confirmation Date", columnWidth = 25)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date firstConfirmationDate;

    @Column(index = 26, header = "Last Confirmation Date", columnWidth = 25)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastConfirmationDate;

    @Column(index = 27, header = "Revision Date", columnWidth = 25)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date revisionDate;

    @Column(index = 28, header = "INTTRA Reference #", columnWidth = 25)
    private String inttraReferenceNumber;

    @Column(index = 29, header = "Forwarder's Reference #", columnWidth = 25)
    private String forwarderReferences;

    @Column(index = 30, header = "Purchase Order #", columnWidth = 25)
    private String purchaseOrderReferences;

    @Column(index = 31, header = "Contract #", columnWidth = 25)
    private String contractNumbers;

    @Column(index = 32, header = "Tariff #", columnWidth = 25)
    private String tariffNumbers;

    @Column(index = 33, header = "Contract Party Reference #", columnWidth = 25)
    private String contractPartyReferences;

    @Column(index = 34, header = "Consignee Reference #", columnWidth = 25)
    private String consigneeReferences;

    @Column(index = 35, header = "Booker Name", columnWidth = 35)
    private String bookerName;

    @Column(index = 36, header = "Booker ID", columnWidth = 25)
    private String bookerCompanyId;

    @Column(index = 37, header = "Shipper Name", columnWidth = 25)
    private String shipperName;

    @Column(index = 38, header = "Shipper ID", columnWidth = 25)
    private String shipperCompanyId;

    @Column(index = 39, header = "Consignee Name", columnWidth = 25)
    private String consigneeName;

    @Column(index = 40, header = "Consignee ID", columnWidth = 25)
    private String consigneeCompanyId;

    @Column(index = 41, header = "Contract Party Name", columnWidth = 25)
    private String contractPartyName;

    @Column(index = 42, header = "Contract Party ID", columnWidth = 25)
    private String contractPartyCompanyId;

    @Column(index = 43, header = "Main Notify Party Name", columnWidth = 25)
    private String mainNotifyPartyName;

    @Column(index = 44, header = "Main Notify Party ID", columnWidth = 25)
    private String mainNotifyPartyCompanyId;

    @Column(index = 45, header = "Additional Notify Party 1 Name", columnWidth = 35)
    private String additionalNotifyParty1Name;

    @Column(index = 46, header = "Additional Notify Party 1  ID", columnWidth = 35)
    private String additionalNotifyParty1CompanyId;

    @Column(index = 47, header = "Additional Notify Party 2 Name", columnWidth = 35)
    private String additionalNotifyParty2Name;

    @Column(index = 48, header = "Additional Notify Party 2 ID", columnWidth = 35)
    private String additionalNotifyParty2CompanyId;

    @Column(index = 49, header = "Forwarder Name", columnWidth = 25)
    private String forwarderName;

    @Column(index = 50, header = "Forwarder ID", columnWidth = 25)
    private String forwarderCompanyId;

    @Column(index = 51, header = "Booking Type", columnWidth = 25)
    private String bookingType;

    private int totalContainerCount;

    private String cargoDescription;

    private String reeferShipment;

    private String hazmatShipment;

    private String ContainersLoaded;

    private String totalTEULoaded;

    private String shipperReferenceNumbers;

    private String customerShipmentId;

    private String childBookingNumbers;

    @Column(index = 52, header = "Carrier Comments", columnWidth = 50)
    private String carrierComments;


    // Agg fields
    private String bk_parties;
    private String bk_references;
    private String bk_transportlegs;
    private String bk_packages;
    private String bk_comments;

}
