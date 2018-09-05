package com.inttra.mercury.booking.model.INTTRACommon.Types;

import lombok.Getter;

public enum ChargeType {
    Additional("Additional Charges"),
    OceanFreight("Basic Freight"),
    DestinationHaulage("Destination Haulage Charges"),
    DestinationTerminalHandling("Destination Port Charges"),
    OriginTerminalHandling("Origin Port Charges"),
    OriginHaulage("Origin Haulage Charges"),
    AllCharges("All Charges");

    @Getter
    private String description;

    ChargeType(String description) {
        this.description = description;
    }
}
