package com.inttra.mercury.xlog.model;

public enum  XlogEventStatus {
    Success(0),
    SuccessWithWarning(1),
    Failure(2),
    Fatal(3);

    private int code;

    private XlogEventStatus(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static XlogEventStatus resolve(int code) {
        if (XlogEventStatus.values().length - 1 < code) {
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
