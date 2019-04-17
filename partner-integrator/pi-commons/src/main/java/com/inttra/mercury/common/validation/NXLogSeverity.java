package com.inttra.mercury.common.validation;


import com.inttra.mercury.common.exception.EException;

public enum NXLogSeverity {
    Info,
    Warning,
    Error,
    Fatal;

    public static NXLogSeverity resolve(int code) {
        NXLogSeverity[] st = NXLogSeverity.values();
        if ((code - 1) > st.length)
            throw new RuntimeException("not valid xlog Severity code : " + code);
        return st[code - 1];
    }

    public static NXLogSeverity resolve(String severity) throws EException {
        NXLogSeverity f = valueOf(NXLogSeverity.class, severity);
        if (f == null) throw new EException("not a valid xlog Severity string " + severity);
        return f;
    }

    public int getCode() {
        return ordinal() + 1;
    }

    public boolean isHigherPriorityThan(NXLogSeverity sev) {
        return getCode() > sev.getCode();
    }
}
