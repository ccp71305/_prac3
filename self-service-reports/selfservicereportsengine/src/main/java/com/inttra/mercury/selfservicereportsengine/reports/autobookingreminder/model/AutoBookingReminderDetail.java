package com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.model;

import com.inttra.mercury.selfservicereportsengine.engine.output.excel.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AutoBookingReminderDetail Model class represents all fields (Some extra too)
 * for "BK Detail" Excel Sheet
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class AutoBookingReminderDetail {

    @Column(index = 0, header = "Carrier", columnWidth = 30)
    private String carrierName;

    @Column(index = 1, header = "Booking Status", columnWidth = 30)
    private String bookingStatus;

    @Column(index = 2, header = "Request Amend Date", columnWidth = 30)
    private String requestAmendDate;

    @Column(index = 3, header = "Booker", columnWidth = 30)
    private String bookerName;

    @Column(index = 4, header = "Booker ID", columnWidth = 30)
    private String bookerId;

    @Column(index = 5, header = "Booker Country", columnWidth = 30)
    private String bookerCountryName;

    @Column(index = 6, header = "INTTRA Ref#", columnWidth = 30)
    private String inttraReferenceNumber;

    @Column(index = 7, header = "Carrier Booking Number", columnWidth = 30)
    private String carrierBookingNumber;

    @Column(index = 8, header = "Shipper's Reference", columnWidth = 30)
    private String shippersReferenceNumber;

    @Column(index = 9, header = "Origin Country", columnWidth = 30)
    private String originCountryName;

    @Column(index = 10, header = "Load Port Country", columnWidth = 30)
    private String loadPortCountryName;

    @Column(index = 11, header = "Load Port City", columnWidth = 30)
    private String loadPortCityName;

    @Column(index = 12, header = "Discharge Port Country", columnWidth = 30)
    private String dischargePortCountryName;

    @Column(index = 13, header = "Destination Country", columnWidth = 30)
    private String destinationCountryName;

    @Column(index = 14, header = "Vessel / Voyage", columnWidth = 30)
    private String vesselVoyage;

    @Column(index = 15, header = "Containers", columnWidth = 30)
    private String totalContainerCount;

    @Column(index = 16, header = "Channel", columnWidth = 30)
    private String channel;

    @Column(index = 17, header = "Service Type", columnWidth = 30)
    private String serviceType;

}
