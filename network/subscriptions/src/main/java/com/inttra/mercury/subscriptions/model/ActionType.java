package com.inttra.mercury.subscriptions.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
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
