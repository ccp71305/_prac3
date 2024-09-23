package com.inttra.mercury.booking.model.INTTRACommon.Types;

public enum GoodsReferenceType {
    StockKeepingUnit("Stock Keeping Unit"),
    VehicleIdentificationNumber("Vehicle Identification Number"),
    PurchaseOrderNumber("Purchase Order Number"),
    ExportLicenseNumber("Export License Number"),
    CanadianCargoControlNumber("Canadian Cargo Control Number"),
    UniqueConsignmentNumber("Unique Consignment Number"),
    ShipmentIdentifyingNumber("Shipment Identifying Number");

    private String description;

    GoodsReferenceType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }
}
