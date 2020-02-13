package com.inttra.mercury.xlog.model;

public enum  XlogEventStatus {
    Success,
    SuccessWithWarning,
    Failure,
    Fatal;

    public int getCode() {
        return ordinal();
    }
    public static XlogEventStatus resolve(int code) {
        if (XlogEventStatus.values().length < code) {
            throw new RuntimeException("Invalid xlog event status code: " + code);
        }
        return XlogEventStatus.values()[code];
    }

    public static XlogEventStatus resolve(String status) {
        XlogEventStatus xStatus = valueOf(XlogEventStatus.class, status);
        if (xStatus == null) {
            throw new RuntimeException("Invalid xlog event status string " + status);
        }
        return xStatus;
    }

    public boolean isHigherPriorityThan(XlogEventStatus sev) {
        return getCode() > sev.getCode();
    }
}
