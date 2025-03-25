package com.inttra.mercury.pi.model.types;

import lombok.Getter;

public enum EquipmentSupplierType {
    ShipperSupplied("Shipper Supplied"),
    CarrierSupplied("Carrier Supplied");

    @Getter
    private String description;

    EquipmentSupplierType(String description) {
        this.description = description;
    }
}
