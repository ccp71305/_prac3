package com.inttra.mercury.blfeed.model.types;

import lombok.Getter;

public enum ChargeReferenceType {
    InvoiceNumber(1, "Invoice Number"),
    FinancialManagementReference(2, "Other Charge Definition");

    @Getter
    private int id;

    @Getter
    private String description;

    ChargeReferenceType(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public static ChargeReferenceType fromValue(int id) {
        for (ChargeReferenceType chargeReferenceType : ChargeReferenceType.values()) {
            if (chargeReferenceType.id == id) {
                return chargeReferenceType;
            }
        }
        throw new IllegalArgumentException();
    }
}