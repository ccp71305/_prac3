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
public class BookingContainerStatusSummary {

    @Column(index = 0, header = "Carrier Booking Number", columnWidth = 25)
    private String carrierBookingNumber;

    @Column(index = 1, header = "Bill of Lading Number", columnWidth = 25)
    private String billOfLadingNumber;

    @Column(index = 2, header = "Carrier Name", columnWidth = 25)
    private String carrierName;

    @Column(index = 3, header = "Move Type", columnWidth = 25)
    private String moveType;

    @Column(index = 4, header = "Place of Carrier Receipt (PLOR)", columnWidth = 35)
    private String placeOfReceipt;

    @Column(index = 5, header = "Earliest/Estimated Departure Date (PLOR)", columnWidth = 45) // PLOR
    private String earliestDepartureDate;

    @Column(index = 6, header = "First Port of Load (POL)", columnWidth = 35)
    private String portOfLoad;

    @Column(index = 7, header = "Estimated Departure Date (POL)", columnWidth = 45) // POL
    private String estimatedDepartureDate;

    @Column(index = 8, header = "Port of Discharge (POD)", columnWidth = 35)
    private String portOfDischarge;

    @Column(index = 9, header = "Estimated Arrival Date (POD)", columnWidth = 35) // POD
    private String estimatedArrivalDate;

    @Column(index = 10, header = "Place of Carrier Delivery (PLOD)", columnWidth = 35)
    private String placeOfDelivery;

    @Column(index = 11, header = "Latest/Estimated Delivery Date (PLOD)", columnWidth = 45) // PLOD
    private String latestDeliveryDate;

    @Column(index = 12, header = "Container Number", columnWidth = 25)
    private String containerNumber;

    @Column(index = 13, header = "Latest Event Vessel", columnWidth = 25)
    private String latestEventVessel;

    @Column(index = 14, header = "Latest Event Voyage", columnWidth = 25)
    private String latestEventVoyage;

    @Column(index = 15, header = "Last Reported Event", columnWidth = 25)
    private String latestReportedEvent;

    @Column(index = 16, header = "Latest Event Date", columnWidth = 25)
    private String latestEventDate;

    @Column(index = 17, header = "Latest Event Location", columnWidth = 25)
    private String latestEventLocation;

}
