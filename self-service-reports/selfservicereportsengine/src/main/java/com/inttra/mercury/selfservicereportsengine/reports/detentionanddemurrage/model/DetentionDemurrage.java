package com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.model;

import com.inttra.mercury.selfservicereportsengine.engine.output.excel.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class DetentionDemurrage {

    @Column(index = 0, header = "Equipment ID", columnWidth = 30)
    private String equipmentId;

    @Column(index = 1, header = "Equipment Size/Type", columnWidth = 30)
    private String equipmentSizeType;

    @Column(index = 2, header = "Carrier Name", columnWidth = 30)
    private String carrierName;

    @Column(index = 3, header = "Booking Number", columnWidth = 30)
    private String bookingNumber;

    @Column(index = 4, header = "Current Event", columnWidth = 30)
    private String currentEvent;

    @Column(index = 5, header = "Current Event Location", columnWidth = 30)
    private String currentEventLocation;

    @Column(index = 6, header = "Current Event Date", columnWidth = 30)
    private String currentEventDate;

    @Column(index = 7, header = "Category", columnWidth = 30)
    private String category;

    @Column(index = 8, header = "Start Event", columnWidth = 30)
    private String startEvent;

    @Column(index = 9, header = "Start Event Location", columnWidth = 30)
    private String startEventLocation;

    @Column(index = 10, header = "Start Event Date", columnWidth = 30)
    private String startEventDate;

    @Column(index = 11, header = "End Event", columnWidth = 30)
    private String endEvent;

    @Column(index = 12, header = "End Event Location", columnWidth = 30)
    private String endEventLocation;

    @Column(index = 13, header = "End Event Date", columnWidth = 30)
    private String endEventDate;

}
