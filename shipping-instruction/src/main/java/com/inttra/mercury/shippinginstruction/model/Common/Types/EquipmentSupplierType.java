package com.inttra.mercury.shippinginstruction.model.Common.Types;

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
