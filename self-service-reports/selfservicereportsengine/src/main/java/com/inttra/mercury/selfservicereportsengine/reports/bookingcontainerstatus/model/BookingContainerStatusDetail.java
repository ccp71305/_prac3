package com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.model;

import com.inttra.mercury.selfservicereportsengine.engine.output.excel.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class BookingContainerStatusDetail {

    @Column(index = 0, header = "Carrier Booking Number", columnWidth = 25)
    private String carrierBookingNumber;

    @Column(index = 1, header = "Bill of Lading Number", columnWidth = 25)
    private String billOfLadingNumber;

    @Column(index = 2, header = "Carrier Name", columnWidth = 25)
    private String carrierName;

    @Column(index = 3, header = "Container Size/Type Code", columnWidth = 35)
    private String containerTypeCode;

    @Column(index = 4, header = "Container Size/Type Desc", columnWidth = 45)
    private String containerTypeDescription;

    @Column(index = 5, header = "Container Number", columnWidth = 25)
    private String containerNumber;

    @Column(index = 6, header = "Vessel Name", columnWidth = 25)
    private String vesselName;

    @Column(index = 7, header = "Voyage Number", columnWidth = 25)
    private String voyageNumber;

    @Column(index = 8, header = "Event Description", columnWidth = 25)
    private String eventDescription;

    @Column(index = 9, header = "Event Date/Time", columnWidth = 25)
    private String eventDateTime;

    @Column(index = 10, header = "Event Location", columnWidth = 25)
    private String eventLocation;
}
