package com.inttra.mercury.xlog.model;

public enum XlogStatus {
    Success,	// 0
    Failure,	// 1
    Processing,
    OnHold;

    public int getCode() {
        return ordinal();
    }

    public static XlogStatus resolve(int code) {
        if (XlogStatus.values().length < code) {
            throw new RuntimeException("Invalid xlog status code: " + code);
        }
        return XlogStatus.values()[code];
    }

    public static XlogStatus resolve(String status) {
        XlogStatus xStatus =valueOf(XlogStatus.class, status);
        if (xStatus == null) {
            throw new RuntimeException("Invalid xlog status string " + status);
        }
        return xStatus;
    }
}
