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
    SQS,
    EDI_WEBHOOK,
    APERAK_WATERMILL,
    EDI_WATERMILL;
}
