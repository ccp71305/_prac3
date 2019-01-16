package com.inttra.mercury.cam.core.service.external;

public enum ConnectionType {
    CARRIER("carrier");

    private final String type;

    ConnectionType(String typeCode) {
        this.type = typeCode;
    }

    public String getType() {
        return type;
    }
}