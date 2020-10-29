package com.inttra.mercury.auth.config;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum OfacCheckType {
    @JsonProperty("ACCUITY")
    ACCUITY,
    @JsonProperty("RPS")
    RPS
}
