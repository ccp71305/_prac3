package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum ReferenceType {
    PurchaseOrderNumber(1, "Purchase Order Number"),
    ShipperReferenceNumber(2, "Shipper Reference Number"),
    FreightForwarderRefNumber(3, "Freight Forwarder Ref Number"),
    BookingNumber(4, "Carrier Booking Number"),
    BrokerReferenceNumber(5, "Broker Reference Number"),
    GovtReferenceNumber(6, "Government Reference Number"),
    BillOfLadingNumber(8, "Bill Of Lading Number"),
    InvoiceNumber(9, "Invoice Number"),
    LetterOfCreditNumber(10, "Letter Of Credit Number"),
    ConsigneeOrderNumber(11, "Consignee Order Number"),
    ContractNumber(12, "Contract Number"),
    TransactionReferenceNumber(13, "Transaction Reference Number"),
    ExporterReferenceNumber(14, "Exporter Reference Number"),
    ExporterLicenseNumber(15, "Exporter License Number"),
    HouseBillOfLadingNumber(16, "House Bill Of LadingNumber"),
    VehicleIdentificationNumber(17, "Vehicle Identification Number"),
    TariffNumber(18, "Tariff Number"),
    INTTRASINumber(19, "INTTRA SI Number"),
    OtherReferenceNumber(20, "Other Reference Number"),
    ;

    @Getter
    private final int id;

    @Getter
    private final String description;

    ReferenceType(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public static ReferenceType fromValue(int id) {
        for (ReferenceType referenceType : ReferenceType.values()) {
            if (referenceType.id == id) {
                return referenceType;
            }
        }
        throw new IllegalArgumentException();
    }
}