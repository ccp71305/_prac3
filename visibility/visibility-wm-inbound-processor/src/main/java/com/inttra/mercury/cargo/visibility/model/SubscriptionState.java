package com.inttra.mercury.cargo.visibility.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public enum SubscriptionState {
    SUBMITTED,
    APPROVED,
    REJECTED,
    CANCELLED
}
