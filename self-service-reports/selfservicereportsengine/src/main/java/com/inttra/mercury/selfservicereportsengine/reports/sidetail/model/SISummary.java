package com.inttra.mercury.selfservicereportsengine.reports.sidetail.model;


//import com.inttra.mercury.selfservicereportsengine.engine.output.excel.Column;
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


    public class SISummary {

        @Column(index = 0,header = "SI ID",columnWidth = 15)
        private String siId;
        @Column(index = 1,header = "First Revision Date",columnWidth = 22)
        private String firstRevesionDate;
        @Column(index = 2,header = "Revision Date",columnWidth = 16)
        private String revisionDate;
        @Column(index = 3,header = "Document Status",columnWidth = 20)
        private String documentStatus;
        @Column(index = 4,header = "ACK STATUS",columnWidth = 14)
        private String ackStatus;
        @Column(index = 5,header = "ACK Date",columnWidth = 14)
        private String ackDate;
        @Column(index = 6,header = "Shipment ID",columnWidth = 18)
        private String shipmentId;
        @Column(index = 7,header = "Carrier Booking Number",columnWidth = 34)
        private String carrierBookingNumber;
        @Column(index = 8,header = "Bill of Lading Number",columnWidth = 24)
        private String billOfLadingNumber;
        @Column(index = 9,header = "Carrier Name",columnWidth = 24)
        private String carrierName;
        @Column(index = 10,header = "Carrier ID",columnWidth = 15)
        private String carrierId;
        @Column(index = 11,header = "Requester",columnWidth = 15)
        private String requester;
        @Column(index = 12,header = "Requester ID",columnWidth = 24)
        private String requesterId;
        @Column(index = 13,header = "Shipper",columnWidth = 15)
        private String shipper;
        @Column(index = 14,header = "Shipper ID",columnWidth = 24)
        private String shipperId;
        @Column(index = 15,header = "Forwarder",columnWidth = 15)
        private String forwarder;
        @Column(index = 16,header = "Forwarder ID",columnWidth = 24)
        private String forwarderId;
        @Column(index = 17,header = "Consignee",columnWidth = 15)
        private String consignee;
        @Column(index = 18,header = "Consignee ID",columnWidth = 24)
        private String consigneeId;
        @Column(index = 19,header = "Notify Party",columnWidth = 15)
        private String notifyParty;
        @Column(index = 20,header = "Notify Party ID",columnWidth = 24)
        private String notifyPartyId;
        @Column(index = 21,header = "Additional Notify Party",columnWidth = 28)
        private String additionalNotifyParty;
        @Column(index = 22,header = "Additional Notify Party ID",columnWidth = 28)
        private String additionalNotifyPartyId;
        @Column(index =23,header = "Additional Notify Party2",columnWidth = 28)
        private String additionalNotifyParty2;
        @Column(index = 24,header = "Additional Notify Party2 ID",columnWidth = 30)
        private String additionalNotifyParty2Id;
        @Column(index = 25,header = "Contract Party",columnWidth = 15)
        private String contractParty;
        @Column(index = 26,header = "Contract Party ID",columnWidth = 18)
        private String contractPartyId;
        @Column(index = 27,header = "Freight Payer",columnWidth = 18)
        private String freightPayer;
        @Column(index = 28,header = "Freight Payer ID",columnWidth = 18)
        private String freightPayerId;
        @Column(index = 29,header = "Move Type",columnWidth = 15)
        private String moveType;
        @Column(index = 30,header = "Shipment Type",columnWidth = 20)
        private String shipmentType;
        @Column(index = 31,header = "Main Vessel",columnWidth = 18)
        private String mainVessel;
        @Column(index = 32,header = "Main Voyage",columnWidth = 18)
        private String mainVoyage;
        @Column(index = 33,header = "Main IMO",columnWidth = 15)
        private String mainIMO;
        @Column(index = 34,header = "Place of Carrier Receipt (PLOR)",columnWidth = 34)
        private String PlaceOfCarrierReceiptPLOR;
        @Column(index = 35,header = "Main Port of Load",columnWidth = 24)
        private String mainPortOfLoad;
        @Column(index = 36,header = "Main Port of Discharge",columnWidth = 30)
        private String mainPortOfDischarge;
        @Column(index = 37,header = "Place of Carrier Delivery (PLOD)",columnWidth = 34)
        private String placeOfCarrierDeliveryPLOD;
        @Column(index = 38,header = "Total Container Count",columnWidth = 26)
        private String totalContainerCount;
        @Column(index = 39, header = "SI Name",columnWidth = 34)
        private String siName;
        @Column(index = 40 ,header = "Channel",columnWidth = 34)
        private String channel;
        @Column(index = 41,header = "Time Sent Out to Carrier",columnWidth = 34)
        private String timeSentOutToCarrier;

}
