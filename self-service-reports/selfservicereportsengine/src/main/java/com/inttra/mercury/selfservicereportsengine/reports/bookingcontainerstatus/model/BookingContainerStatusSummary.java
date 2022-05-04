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

    @Column(index = 0)
    private String carrierBookingNumber;

    @Column(index = 1)
    private String billOfLadingNumber;

    @Column(index = 2)
    private String carrierName;

    @Column(index = 3)
    private String moveType;

    @Column(index = 4)
    private String placeOfReceipt;

    @Column(index = 5) // PLOR
    private String earliestDepartureDate;

    @Column(index = 6)
    private String portOfLoad;

    @Column(index = 7) // POL
    private String estimatedDepartureDate;

    @Column(index = 8)
    private String portOfDischarge;

    @Column(index = 9) // POD
    private String estimatedArrivalDate;

    @Column(index = 10)
    private String placeOfDelivery;

    @Column(index = 11) // PLOD
    private String latestDeliveryDate;

    @Column(index = 12)
    private String containerNumber;

    @Column(index = 13)
    private String latestEventVessel;

    @Column(index = 14)
    private String latestEventVoyage;

    @Column(index = 15)
    private String latestReportedEvent;

    @Column(index = 16)
    private String latestEventDate;

    @Column(index = 17)
    private String latestEventLocation;

}
