package com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types;

import lombok.Getter;

public enum PaymentTermType {
    Prepaid("Pre-paid"),
    Collect("Collect"),
    PayableElsewhere("Payable Elsewhere"),
    ThirdPartyToPay("Third Party to Pay");

    @Getter
    private String description;

    PaymentTermType(String description) {
        this.description = description;
    }
}
