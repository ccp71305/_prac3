package com.inttra.mercury.rates.commons.domain.model;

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
