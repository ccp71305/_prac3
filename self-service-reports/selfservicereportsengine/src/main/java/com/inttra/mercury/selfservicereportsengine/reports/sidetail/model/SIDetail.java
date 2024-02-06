package com.inttra.mercury.selfservicereportsengine.reports.sidetail.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.selfservicereportsengine.engine.output.excel.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@JsonIgnoreProperties(ignoreUnknown = true)

public class SIDetail {
    private String siId;
    @Column(index = 1,header = "First Revision Date",columnWidth = 10)
    private String firstRevesionDate;
    @Column(index = 2,header = "Revision Date",columnWidth = 14)
    private String revisionDate;
    @Column(index = 3,header = "Document Status",columnWidth = 14)
    private String documentStatus;
    @Column(index = 4,header = "ACK STATUS",columnWidth = 14)
    private String ackStatus;
    @Column(index = 5,header = "ACK Date",columnWidth = 12)
    private String ackDate;
    @Column(index = 6,header = "Shipment ID",columnWidth = 14)
    private String shipmentId;
    @Column(index = 7,header = "Carrier Booking Number",columnWidth = 14)
    private String carrierBookingNumber;
    @Column(index = 8,header = "Bill of Lading Number",columnWidth = 14)
    private String billOfLadingNumber;
    @Column(index = 9,header = "Shipper Reference",columnWidth = 14)
    private String shipperReference;
    @Column(index = 10,header = "Forwarder Reference",columnWidth = 14)
    private String forwarderReference;
    @Column(index = 11,header = "Contract Reference",columnWidth = 14)
    private String contractReference;
    @Column(index = 12,header = "Export Reference",columnWidth = 14)
    private String exportReference;
    @Column(index = 13,header = "PO Number",columnWidth = 14)
    private String poNumber;
    @Column(index = 14,header = "Consignee Order Reference",columnWidth = 10)
    private String consigneeOrderReference;
    @Column(index = 15,header = "ITN Reference",columnWidth = 10)
    private String intReference;
    @Column(index = 16,header = "FMC Reference",columnWidth = 10)
    private String fmcReference;
    @Column(index = 17,header = "Carrier Name",columnWidth = 10)
    private String carrierName;
    @Column(index = 18,header = "Carrier ID",columnWidth = 16)
    private String carrierId;
    @Column(index = 19,header = "Requester",columnWidth = 16)
    private String requester;
    @Column(index = 20,header = "Requester ID",columnWidth = 14)
    private String requesterId;
    @Column(index = 21,header = "Shipper",columnWidth = 16)
    private String shipper;
    @Column(index = 22,header = "Shipper ID",columnWidth = 14)
    private String shipperId;
    @Column(index = 23,header = "Forwarder",columnWidth = 14)
    private String forwarder;
    @Column(index = 24,header = "Forwarder ID",columnWidth = 14)
    private String forwarderId;
    @Column(index = 25,header = "Consignee",columnWidth = 16)
    private String consignee;
    @Column(index = 26,header = "Consignee ID",columnWidth = 14)
    private String consigneeId;
    @Column(index = 27,header = "Notify Party",columnWidth = 16)
    private String notifyParty;
    @Column(index = 28,header = "Notify Party ID",columnWidth = 14)
    private String notifyPartyId;
    @Column(index = 29,header = "Additional Notify Party",columnWidth = 14)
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
//    @Column(index = 41,header = "Container ID",columnWidth = 10)
//    private String containerId;
    @Column(index = 41,header = "Main IMO",columnWidth = 10)
    private String mainIMO;
    @Column(index = 42,header = "Place of Carrier Receipt (PLOR)",columnWidth = 16)
    private String PlaceOfCarrierReceiptPLOR;
    @Column(index = 43,header = "Main Port of Load",columnWidth = 16)
    private String mainPortOfLoad;
    @Column(index = 44,header = "Main Port of Discharge",columnWidth = 16)
    private String mainPortOfDischarge;
    @Column(index = 45,header = "Place of Carrier Delivery (PLOD)",columnWidth = 16)
    private String placeOfCarrierDeliveryPLOD;
    @Column(index = 46,header = "Container Number",columnWidth = 16)
    private String containerNumber;
    @Column(index = 47,header = "Container Type Code",columnWidth = 16)
    private String containerTypeCode;
    @Column(index = 48,header = "Container Type Description",columnWidth = 18)
    private String containerTypeDescription;
    @Column(index = 49,header = "Package Level",columnWidth = 10)
    private String packageLevel;
    @Column(index = 50,header = "Marks and Numbers",columnWidth = 10)
    private String marksAndNumbers;
    @Column(index = 51,header = "Package Count",columnWidth = 10)
    private String packageCount;
    @Column(index = 52,header = "Package Type",columnWidth = 10)
    private String packageType;
    @Column(index = 53,header = "Cargo Description",columnWidth = 18)
    private String cargoDescription;
    @Column(index = 54,header = "HS Code",columnWidth = 10)
    private String hsCode;
    @Column(index = 55,header = "NCM Code",columnWidth = 10)
    private String ncmCode;
    @Column(index = 56,header = "Schedule B Code",columnWidth = 10)
    private String scheduleBCode;
    @Column(index = 57,header = "Dangerous Goods Number",columnWidth = 10)
    private String dangerousGoodsNumber;
    @Column(index = 58,header = "Reefer Comments",columnWidth = 10)
    private String refferComments;
    @Column(index = 59,header = "Temperature",columnWidth = 16)
    private String temperature;
    @Column(index = 60,header = "Weight",columnWidth = 16)
    private String weight;

}
