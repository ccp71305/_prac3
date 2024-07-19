package com.inttra.mercury.webbl.model.types;

import lombok.Getter;

public enum EquipmentReferenceType {
    CustomerProcessSpecificationNumber(2),
    CustomsReleaseCode(1),
    VehicleIdentificationNumber(3),
    OrderNumber(4);

    @Getter
    private final int id;

    EquipmentReferenceType(int id) {
        this.id = id;
    }

    public static EquipmentReferenceType fromValue(int id) {
        for (EquipmentReferenceType equipmentReferenceType : EquipmentReferenceType.values()) {
            if (equipmentReferenceType.id == id) {
                return equipmentReferenceType;
            }
        }
        throw new IllegalArgumentException();
    }
}
