package com.inttra.mercury.subscription.model;

public enum ActionType {
    EMAIL,
    EDI,
    ERROR_EMAIL,
    APERAK_EDI,
    WEBHOOK,
    EDI_WEBHOOK,

    // shipping instruction
    ANSI,
    XML;
}
