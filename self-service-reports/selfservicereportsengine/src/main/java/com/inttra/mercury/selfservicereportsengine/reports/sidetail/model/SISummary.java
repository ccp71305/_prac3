package com.inttra.mercury.selfservicereportsengine.reports.sidetail.model;


import com.inttra.mercury.selfservicereportsengine.engine.output.excel.Column;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.GroupHeader;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.GroupHeaders;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@GroupHeaders(value = {
        @GroupHeader(rowIndex = 0, title = "Number of Shipping Instructions", mergeCells = true, mergeCellsStartAt = "B1", mergeCellsEndAt = "F1"),
        @GroupHeader(rowIndex = 0 , title = "Average time in minutes" , mergeCells = true , mergeCellsStartAt = "H1", mergeCellsEndAt = "J1")
})
//not needed any group headers
    public class SISummary {

        @Column(index = 0,header = "SI ID",columnWidth = 10)
        private String siId;
        @Column(index = 1,header = "First Revision Date",columnWidth = 10)
        private String firstRevesionDate;
        @Column(index = 2,header = "Revision Date",columnWidth = 10)
        private String revisionDate;
        @Column(index = 3,header = "Document Status",columnWidth = 10)
        private String documentStatus;
        @Column(index = 4,header = "ACK STATUS",columnWidth = 10)
        private String ackStatus;
        @Column(index = 5,header = "ACK Date",columnWidth = 10)
        private String ackDate;
        @Column(index = 6,header = "Shipment ID",columnWidth = 10)
        private String shipmentId;
        @Column(index = 7,header = "Carrier Booking Number",columnWidth = 10)
        private String carrierBookingNumber;
        @Column(index = 8,header = "Bill of Lading Number",columnWidth = 10)
        private String billOfLadingNumber;
        @Column(index = 17,header = "Carrier Name",columnWidth = 10)
        private String carrierName;
        @Column(index = 18,header = "Carrier ID",columnWidth = 10)
        private String carrierId;
        @Column(index = 19,header = "Requester",columnWidth = 10)
        private String requester;
        @Column(index = 20,header = "Requester ID",columnWidth = 10)
        private String requesterId;
        @Column(index = 21,header = "Shipper",columnWidth = 10)
        private String shipper;
        @Column(index = 22,header = "Shipper ID",columnWidth = 10)
        private String shipperId;
        @Column(index = 23,header = "Forwarder",columnWidth = 10)
        private String forwarder;
        @Column(index = 24,header = "Forwarder ID",columnWidth = 10)
        private String forwarderId;
        @Column(index = 25,header = "Consignee",columnWidth = 10)
        private String consignee;
        @Column(index = 26,header = "Consignee ID",columnWidth = 10)
        private String consigneeId;
        @Column(index = 27,header = "Notify Party",columnWidth = 10)
        private String notifyParty;
        @Column(index = 28,header = "Notify Party ID",columnWidth = 10)
        private String notifyPartyId;
        @Column(index = 29,header = "Additional Notify Party",columnWidth = 10)
        private String additionalNotifyParty;
        @Column(index = 30,header = "Additional Notify Party ID",columnWidth = 10)
        private String additionalNotifyPartyId;
        @Column(index =31,header = "Additional Notify Party2",columnWidth = 10)
        private String additionalNotifyParty2;
        @Column(index = 32,header = "Additional Notify Party2 ID",columnWidth = 10)
        private String additionalNotifyParty2Id;
        @Column(index = 33,header = "Contract Party",columnWidth = 10)
        private String contractParty;
        @Column(index = 34,header = "Contract Party ID",columnWidth = 10)
        private String contractPartyId;
        @Column(index = 35,header = "Freight Payer",columnWidth = 10)
        private String freightPayer;
        @Column(index = 36,header = "Freight Payer ID",columnWidth = 10)
        private String freightPayerId;
        @Column(index = 37,header = "Move Type",columnWidth = 10)
        private String moveType;
        @Column(index = 38,header = "Shipment Type",columnWidth = 10)
        private String shipmentType;
        @Column(index = 39,header = "Main Vessel",columnWidth = 10)
        private String mainVessel;
        @Column(index = 40,header = "Main Voyage",columnWidth = 10)
        private String mainVoyage;
        @Column(index = 41,header = "Container ID",columnWidth = 10)
        private String containerId;
        @Column(index = 42,header = "Main IMO",columnWidth = 10)
        private String mainIMO;
        @Column(index = 43,header = "Place of Carrier Receipt (PLOR)",columnWidth = 10)
        private String PlaceOfCarrierReceiptPLOR;
        @Column(index = 44,header = "Main Port of Load",columnWidth = 10)
        private String mainPortOfLoad;
        @Column(index = 45,header = "Main Port of Discharge",columnWidth = 10)
        private String mainPortOfDischarge;
        @Column(index = 46,header = "Place of Carrier Delivery (PLOD)",columnWidth = 10)
        private String placeOfCarrierDeliveryPLOD;

//    not presnet in siDetail.java
        @Column(index = 39,header = "Total Container Count",columnWidth = 10)
        private String total_container_count;

}
