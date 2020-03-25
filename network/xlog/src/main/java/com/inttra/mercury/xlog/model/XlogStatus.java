package com.inttra.mercury.xlog.model;

public enum XlogStatus {
    Success(0),
    Failure(1),
    Processing(2),
    OnHold(3);

    private int code;

    private XlogStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return this.code;
    }

    public static XlogStatus resolve(int code) {
        if (XlogStatus.values().length - 1 < code) {
            throw new RuntimeException("Invalid xlog status code: " + code);
        }
        return XlogStatus.values()[code];
    }

    public static XlogStatus resolve(String status) {
        XlogStatus xStatus = valueOf(XlogStatus.class, status);
        if (xStatus == null) {
            throw new RuntimeException("Invalid xlog status string " + status);
        }
        return xStatus;
    }
}
