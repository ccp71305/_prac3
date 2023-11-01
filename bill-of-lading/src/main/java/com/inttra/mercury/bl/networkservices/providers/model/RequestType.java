package com.inttra.mercury.bl.networkservices.providers.model;

public enum RequestType {
    Register,
    Connect;

    public static RequestType from(String value) {
        try {
            return RequestType.valueOf(value);
        }
        catch (Exception ex) {
            throw new IllegalArgumentException("Invalid Request type: " + value);
        }
    }
}
