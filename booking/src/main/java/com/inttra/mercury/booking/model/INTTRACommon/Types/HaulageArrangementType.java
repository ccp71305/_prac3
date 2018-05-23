package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.Getter;

public enum HaulageArrangementType {
    CarrierCarrier("Carrier haulage at Origin, Carrier haulage at Destination (CC)"),
    CarrierMerchant("Carrier haulage at Origin, Merchant haulage at Destination (CM)"),
    MerchantCarrier("Merchant haulage at Origin, Carrier haulage at Destination (MC)"),
    MerchantMerchant("Merchant haulage at Origin, Merchant haulage at Destination (MM)");

    @Getter
    private String description;

    HaulageArrangementType(String description) {
        this.description = description;
    }
}
