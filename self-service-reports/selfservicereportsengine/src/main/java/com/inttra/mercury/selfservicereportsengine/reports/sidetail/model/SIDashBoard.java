package com.inttra.mercury.selfservicereportsengine.reports.sidetail.model;

import com.inttra.mercury.selfservicereportsengine.engine.output.excel.Column;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.GroupHeader;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.GroupHeaders;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Booking detail Model class representing all the field (Some extra too)
 * for "Dashboard" Excel Sheet
 *  @GroupHeader -> represents the Grouped/Merged Columns Header definition.
 */

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data

@GroupHeaders(value = {
        @GroupHeader(rowIndex = 0, title = "Carrier",mergeCells = true, mergeCellsStartAt = "A1", mergeCellsEndAt = "B1" ),
        @GroupHeader(rowIndex = 0, title = "NUMBER OF SHIPPING INSTRUCTIONS", mergeCells = true, mergeCellsStartAt = "C1", mergeCellsEndAt = "G1"),
        @GroupHeader(rowIndex = 0, title = "AVERAGE TIME IN MINUTES", mergeCells = true, mergeCellsStartAt = "H1", mergeCellsEndAt = "J1")

})

public class SIDashBoard {
    @Column(index = 0, header = "    ", columnWidth = 34)
    private String carrierCompanyName;

    @Column(index = 1, header = "Received \n by INTTRA", columnWidth = 34)
    private String originalSiId;

    @Column(index = 2, header = "Sent by INTTRA\n to Carrier", columnWidth = 34)
    private String sentByInttraToCarrierCount;

    @Column(index = 3, header = "Accepted \n by Carrier", columnWidth = 34)
    private String acceptedAskStatus;

    @Column(index = 4, header = "Not \n Acknowledged by \nCarrier", columnWidth = 34)
    private String pendingAckStatus;

    @Column(index = 5, header = "Rejected \n by Carrier", columnWidth = 34)
    private String rejectedAckStatus;

    @Column(index = 6, header = "Completed \n "+"\nCycle %", columnWidth = 34)
    private String completedCycle;

    @Column(index = 7, header = "INTTRA to \n Carrier", columnWidth = 34)
    private String inttraToCarrier;

    @Column(index = 8, header = "Carrier tt \n Ack Accepted", columnWidth = 34)
    private String carrierToAccepted;

    @Column(index = 9, header = "INTTRA to \n Ack Accepted", columnWidth = 34)
    private String inttraToAccepted;

}
