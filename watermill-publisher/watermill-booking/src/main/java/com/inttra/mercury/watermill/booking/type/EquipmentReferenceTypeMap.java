package com.inttra.mercury.watermill.booking.type;

import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentReferenceType;

public enum EquipmentReferenceTypeMap {
    VEHICLE_IDENTIFICATION_NUMBER(EquipmentReferenceType.VehicleIdentificationNumber, com.e2open.watermill.proto.logistics.EquipmentReferenceType.EQUIPMENT_REFERENCE_VEHICLE_IDENTIFICATION_NUMBER),
    PURCHASE_ORDER_NUMBER(EquipmentReferenceType.PurchaseOrderNumber, com.e2open.watermill.proto.logistics.EquipmentReferenceType.EQUIPMENT_REFERENCE_PURCHASE_ORDER_NUMBER),
    UNIQUE_CONSIGNMENT_NUMBER(EquipmentReferenceType.UniqueConsignmentNumber, com.e2open.watermill.proto.logistics.EquipmentReferenceType.EQUIPMENT_REFERENCE_UNIQUE_CONSIGNMENT_NUMBER),
    CANADIAN_CARGO_CONTROL_NUMBER(EquipmentReferenceType.CanadianCargoControlNumber, com.e2open.watermill.proto.logistics.EquipmentReferenceType.EQUIPMENT_REFERENCE_CANADIAN_CARGO_CONTROL_NUMBER),
    CUSTOMER_LOAD_REFERENCE(EquipmentReferenceType.CustomerLoadReference, com.e2open.watermill.proto.logistics.EquipmentReferenceType.EQUIPMENT_REFERENCE_CUSTOMER_LOAD_REFERENCE),
    CONTAINER_RELEASE_NUMBER(EquipmentReferenceType.ContainerReleaseNumber, com.e2open.watermill.proto.logistics.EquipmentReferenceType.EQUIPMENT_REFERENCE_CONTAINER_RELEASE_NUMBER),
    DEFAULT(null, com.e2open.watermill.proto.logistics.EquipmentReferenceType.EQUIPMENT_REFERENCE_TYPE_UNSPECIFIED);

    private final EquipmentReferenceType value;
    private final com.e2open.watermill.proto.logistics.EquipmentReferenceType protobufValue;

    EquipmentReferenceTypeMap(EquipmentReferenceType value, com.e2open.watermill.proto.logistics.EquipmentReferenceType protobufValue) {
        this.value = value;
        this.protobufValue = protobufValue;
    }

    public static com.e2open.watermill.proto.logistics.EquipmentReferenceType resolve(EquipmentReferenceType equipmentReferenceType) {
        EquipmentReferenceTypeMap[] values = EquipmentReferenceTypeMap.values();
        for (EquipmentReferenceTypeMap val : values) {
            if (val.value == equipmentReferenceType)
                return val.protobufValue;
        }
        return DEFAULT.protobufValue;
    }
}

