package com.inttra.mercury.common.ilog;


import com.inttra.mercury.common.exception.EException;

public enum NXLogStatus {
    Success,    // 0
    Failure,    // 1
    Processing,
    OnHold;

    public static NXLogStatus resolve(int code) {
        NXLogStatus[] st = NXLogStatus.values();
        if (code > st.length)
            throw new RuntimeException("not valid xlog status code : " + code);
        return st[code];
    }

    public static NXLogStatus resolve(String status) throws EException {
        NXLogStatus f = valueOf(NXLogStatus.class, status);
        if (f == null) throw new EException("not a valid xlog status string " + status);
        return f;
    }

    public int getCode() {
        return ordinal();
    }

}
