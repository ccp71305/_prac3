package com.inttra.mercury.auth.config;

public enum OfacCheckType {
    ACCUITY("ACCUITY"),
    RPS("RPS");

    private final String checkType;

    OfacCheckType(String checkType) {
        this.checkType = checkType;
    }

    public static OfacCheckType fromString(String checkTypeValue) {
        return OfacCheckType.valueOf(checkTypeValue);
    }
}
