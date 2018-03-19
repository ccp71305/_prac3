package com.inttra.mercury.booking.networkservices.subscription.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum ActionType {
    EMAIL(""),
    EDI("IntegrationProfileFormat");

    @Getter
    private String networkServiceFormatType;
}
