package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.GoodsReferenceType;

public enum GoodsReferenceTypeMap {
    STOCK_KEEPING_UNIT(GoodsReferenceType.StockKeepingUnit, com.e2open.watermill.proto.logistics.GoodsReferenceType.GOODS_REFERENCE_TYPE_STOCK_KEEPING_UNIT),
    VEHICLE_IDENTIFICATION_NUMBER(GoodsReferenceType.VehicleIdentificationNumber, com.e2open.watermill.proto.logistics.GoodsReferenceType.GOODS_REFERENCE_TYPE_VEHICLE_IDENTIFICATION_NUMBER),
    PURCHASE_ORDER_NUMBER(GoodsReferenceType.PurchaseOrderNumber, com.e2open.watermill.proto.logistics.GoodsReferenceType.GOODS_REFERENCE_TYPE_PURCHASE_ORDER_NUMBER),
    EXPORT_LICENSE_NUMBER(GoodsReferenceType.ExportLicenseNumber, com.e2open.watermill.proto.logistics.GoodsReferenceType.GOODS_REFERENCE_TYPE_EXPORT_LICENSE_NUMBER),
    CANADIAN_CARGO_CONTROL_NUMBER(GoodsReferenceType.CanadianCargoControlNumber, com.e2open.watermill.proto.logistics.GoodsReferenceType.GOODS_REFERENCE_TYPE_CANADIAN_CARGO_CONTROL_NUMBER),
    UNIQUE_CONSIGNMENT_NUMBER(GoodsReferenceType.UniqueConsignmentNumber, com.e2open.watermill.proto.logistics.GoodsReferenceType.GOODS_REFERENCE_TYPE_UNIQUE_CONSIGNMENT_NUMBER),
    SHIPMENT_IDENTIFYING_NUMBER(GoodsReferenceType.ShipmentIdentifyingNumber, com.e2open.watermill.proto.logistics.GoodsReferenceType.GOODS_REFERENCE_TYPE_SHIPMENT_IDENTIFYING_NUMBER),
    DEFAULT(null, com.e2open.watermill.proto.logistics.GoodsReferenceType.GOODS_REFERENCE_TYPE_UNSPECIFIED);

    private final GoodsReferenceType value;
    private final com.e2open.watermill.proto.logistics.GoodsReferenceType protobufValue;

    GoodsReferenceTypeMap(GoodsReferenceType value, com.e2open.watermill.proto.logistics.GoodsReferenceType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.GoodsReferenceType resolve(GoodsReferenceType goodsReferenceType) {
        GoodsReferenceTypeMap[] values = GoodsReferenceTypeMap.values();
        for (GoodsReferenceTypeMap val : values) {
            if (val.value.equals(goodsReferenceType))
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

