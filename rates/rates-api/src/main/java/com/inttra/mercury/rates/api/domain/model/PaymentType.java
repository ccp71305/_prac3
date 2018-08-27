package com.inttra.mercury.rates.api.domain.model;

import lombok.Getter;

public enum PaymentType {

    PREPAID("Prepaid"),
    COLLECT("Collect"),
    PAYABLEELSEWHERE("Payable elswhere");

    @Getter
    private final String description;

    private PaymentType(String description) {
        this.description = description;
    }
}
