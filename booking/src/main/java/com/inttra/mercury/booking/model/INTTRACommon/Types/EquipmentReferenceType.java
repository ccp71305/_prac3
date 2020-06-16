package com.inttra.mercury.booking.model.INTTRACommon.Types;

public enum EquipmentReferenceType {
    VehicleIdentificationNumber("Vehicle Identification Number"),
    PurchaseOrderNumber("Purchase Order Number"),
    UniqueConsignmentNumber("Unique Consignment Number"),
    CanadianCargoControlNumber("Canadian Cargo Control Number"),
    CustomerLoadReference("Customer Load Reference"),
    LogicalContainerNumber("Logical Container Number"),
    ContainerReleaseNumber("Container Release Number"),
    CustomerLoadPreference("Customer Load Preference");

    private String description;

    EquipmentReferenceType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return this.description;
    }
}
