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
 * Booking Summary Model class representing all the field (Some extra too)
 * for "Summary" Excel Sheet
 *  @GroupHeader -> represents the Grouped/Merged Columns Header  definition.
 */

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@GroupHeaders(value = {
        @GroupHeader(rowIndex = 0, title = "SOURCE: BOOKING", mergeCells = true, mergeCellsStartAt = "A1", mergeCellsEndAt = "X1")
})
public class BookingSummary {

    @Column(index = 0, header = "Status", columnWidth = 25)
    private String status;

    @Column(index = 1, header = "Carrier Name", columnWidth = 35)
    private String carrierName;

    @Column(index = 2, header = "Carrier Booking #", columnWidth = 25)
    private String carrierBookingNumber;

    @Column(index = 3, header = "Place of Carrier Receipt (PLOR)", columnWidth = 35)
    private String plorLocation;

    @Column(index = 4, header = "Earliest/Estimated Departure Date (PLOR)", columnWidth = 45)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date plorETD;

    @Column(index = 5, header = "First Port of Load (POL)", columnWidth = 35)
    private String polLocation;

    @Column(index = 6, header = "Estimated Departure Date (POL)", columnWidth = 35)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date polETD;

    @Column(index = 7, header = "Final Port of Discharge (POD)", columnWidth = 35)
    private String podLocation;

    @Column(index = 8, header = "Estimated Arrival Date (POD)", columnWidth = 35)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date podETA;

    @Column(index = 9, header = "Place of Carrier Delivery (PLOD)", columnWidth = 35)
    private String plodLocation;

    @Column(index = 10, header = "Latest/Estimated Delivery Date (PLOD)", columnWidth = 45)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date plodETA;

    @Column(index = 11, header = "Total Container Count", columnWidth = 25)
    private int totalContainerCount;

    @Column(index = 12, header = "Cargo Description", columnWidth = 25)
    private String cargoDescription;

    @Column(index = 13, header = "Reefer Shipment", columnWidth = 25)
    private String reeferShipment;

    @Column(index = 14, header = "Hazmat Shipment", columnWidth = 25)
    private String hazmatShipment;

    @Column(index = 15, header = "INTTRA Booked Containers Loaded", columnWidth = 45)
    private String containersLoaded;

    @Column(index = 16, header = "TEU Loaded", columnWidth = 25)
    private String totalTEULoaded;

    @Column(index = 17, header = "Shipper Reference #", columnWidth = 25)
    private String shipperReferenceNumbers;

    @Column(index = 18, header = "Customer Shipment ID", columnWidth = 25)
    private String customerShipmentId;

    @Column(index = 19, header = "Forwarder's Reference #", columnWidth = 25)
    private String forwarderReferenceNumbers;

    @Column(index = 20, header = "Contract #", columnWidth = 25)
    private String contractNumbers;

    @Column(index = 21, header = "INTTRA Reference #", columnWidth = 25)
    private String inttraReferenceNumbers;

    private String childBookingNumbers;

    @Column(index = 22, header = "Booking Type", columnWidth = 25)
    private String bookingType;

    @Column(index = 23, header = "Last Updated Date", columnWidth = 25)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastUpdatedDate;
}
