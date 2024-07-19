package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum GoodsReferenceType {
    StockKeepingUnit(1, "SKU number of commodity"),
    FreightTariffNumber(2, "Tariff number"),
    PurchaseOrderNumber(3, "Purchase order number"),
    VehicleIdentificationNumber(4, "Vehicle Identification Number"),
    ExportLicense(5, "Export License");

    @Getter
    private final int id;
    @Getter
    private final String description;

    GoodsReferenceType(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public static GoodsReferenceType fromValue(int id) {
        for (GoodsReferenceType goodsReferenceType : GoodsReferenceType.values()) {
            if (goodsReferenceType.id == id) {
                return goodsReferenceType;
            }
        }
        throw new IllegalArgumentException();
    }
}