package com.inttra.mercury.booking.model.INTTRACommon.Types;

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
