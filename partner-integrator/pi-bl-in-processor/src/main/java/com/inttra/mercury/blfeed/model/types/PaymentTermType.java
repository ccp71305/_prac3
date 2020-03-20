package com.inttra.mercury.blfeed.model.types;

import lombok.Getter;

public enum PaymentTermType {
    Collect(1, "Collect"),
    Prepaid(2, "Pre-paid"),
    PayableElsewhere(3, "Payable Elsewhere"),
    ThirdPartyToPay(4, "Third Party to Pay");

    @Getter
    private String description;

    @Getter
    private int id;

    PaymentTermType(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public static PaymentTermType fromValue(int id) {
        for (PaymentTermType paymentTermType : PaymentTermType.values()) {
            if (paymentTermType.id == id) {
                return paymentTermType;
            }
        }
        throw new IllegalArgumentException();
    }
}
