package com.inttra.mercury.cam.forecast.validator;

public enum ConnectionType {
    CUSTOMER("customer"),
    CARRIER("carrier");

    private final String type;

    ConnectionType(String typeCode) {
        this.type = typeCode;
    }

    public String getType() {
        return type;
    }
}