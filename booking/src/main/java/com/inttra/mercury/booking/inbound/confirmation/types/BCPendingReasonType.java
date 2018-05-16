package com.inttra.mercury.booking.inbound.confirmation.types;

import lombok.Getter;

public enum BCPendingReasonType {
    EquipmentAvailabilityVerification("Equipment"),
    HazardousCommodityVerification("Hazardous"),
    ChargeVerification("Charge Verification"),
    SlotsAvailabilityVerification("Slots");

    @Getter
    private String description;

    BCPendingReasonType(String description) {
        this.description = description;
    }

}
