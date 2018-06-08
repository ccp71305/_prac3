package com.inttra.mercury.rates.model;

import lombok.Getter;

public enum PaymentType {

    PREPAID("Prepaid"),
    COLLECT("Collect"),
    PAYABLEELSEWHERE("Payable elswhere"),
    THIRDPARTYTOPAY("ThirdPartyToPay");

    @Getter
    private String description;

    private PaymentType(String description) {
        this.description = description;
    }
}
