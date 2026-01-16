package com.inttra.mercury.cargo.visibility.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public enum ReferenceType {
    FreightTariffNumber("Freight Tariff Number"),
    ContractPartyReferenceNumber("Contract Party Reference Number"),
    OutboundBookingAgentRefNumber("Outbound Booking Agent Ref Number"),
    CarrierSourceBookingNumber("Carrier Source Booking Number"),
    VehicleIdentificationNumber("Vehicle Identification Number"),
    ConsigneeReferenceNumber("Consignee Reference Number"),
    BillOfLadingNumber("Bill Of Lading Number"),
    BookingNumber("Booking Number"),
    LocalBookingNumber("Local Booking Number"),
    ContractNumber("Contract Number"),
    ExportLicenseNumber("Export License Number"),
    FreightForwarderRefNumber("Freight Forwarder Ref Number"),
    ContractLineItemNumber("Contract Line Item Number"),
    PurchaseOrderNumber("Purchase Order Number"),
    ShipperReferenceNumber("Shipper Reference Number"),
    ContainerReleaseNumber("Container Release Number"),
    INTTRAReferenceNumber("INTTRA Reference Number"),
    CanadianCargoControlNumber("Canadian Cargo Control Number"),
    ShipmentID("Shipment ID"),
    UniqueConsignmentNumber("Unique Consignment Number"),
    OrderingCustomerSecondReferenceNumber("Ordering Customer's Second Reference Number"),
    OriginatorsReference("Originator's reference"),
    InternalTransactionNumber("Internal Transaction Number"),
    HouseBillOfLadingNumber("House Bill of Lading Number");

    private final String description;

    ReferenceType(String description) {
        this.description = description;
    }
}
