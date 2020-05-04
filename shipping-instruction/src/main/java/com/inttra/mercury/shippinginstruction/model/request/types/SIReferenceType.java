package com.inttra.mercury.shippinginstruction.model.request.types;

public enum SIReferenceType {
    FreightTariffNumber("Freight Tariff Number"),
    ContractPartyReferenceNumber("Contract Party Reference Number"),
    OutboundBookingAgentRefNumber("Outbound Booking Agent Ref Number"),
    VehicleIdentificationNumber("Vehicle Identification Number"),
    ConsigneeReferenceNumber("Consignee Reference Number"),
    BillOfLadingNumber("Bill Of Lading Number"),
    BookingNumber("Carrier Booking Number"),
    ContractNumber("Contract Number"),
    ExportLicenseNumber("Export License Number"),
    FreightForwarderRefNumber("Freight Forwarder Ref Number"),
    ContractLineItemNumber("Contract Line Item Number"),
    PurchaseOrderNumber("Purchase Order Number"),
    ShipperReferenceNumber("Shipper Reference Number"),
    CanadianCargoControlNumber("Canadian Cargo Control Number"),
    UniqueConsignmentNumber("Unique Consignment Number"),
    ConsigneeOrderNumber("Consignee Order Number"),
    ExportersReferenceNumber("Exporters Reference Number"),
    GovtAssignedIdentifier("Govt Assigned Identifier"),
    InvoiceNumber("Invoice Number"),
    InternalTransactionNumber("Internal Transaction Number"),
    ShipmentID("Shipment ID"),
    INTTRAReferenceNumber("INTTRA Reference Number"),
    OrderingCustomerSecondReferenceNumber("Ordering Customer's Second Reference Number"),
    BrokerReferenceNumber("Broker Reference Number"),
    LetterOfCreditNumber("Letter Of Credit Number"),
    StockKeepingUnit("Stock Keeping Unit (SKU)"),
    CustomsReleaseCode("Customs Release Code");


    private String description;

    SIReferenceType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }
}
