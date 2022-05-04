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

    @Column(index = 0)
    private String carrierBookingNumber;

    @Column(index = 1)
    private String billOfLadingNumber;

    @Column(index = 2)
    private String carrierName;

    @Column(index = 3)
    private String containerTypeCode;

    @Column(index = 4)
    private String containerTypeDescription;

    @Column(index = 5)
    private String containerNumber;

    @Column(index = 6)
    private String vesselName;

    @Column(index = 7)
    private String voyageNumber;

    @Column(index = 8)
    private String eventDescription;

    @Column(index = 9)
    private String eventDateTime;

    @Column(index = 10)
    private String eventLocation;
}
