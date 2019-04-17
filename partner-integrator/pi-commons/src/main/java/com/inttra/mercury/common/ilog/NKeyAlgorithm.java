package com.inttra.mercury.common.ilog;

import com.inttra.mercury.common.exception.EException;

public enum NKeyAlgorithm {
    MD5(1),
    Hash(2);
    int _code = 0;

    NKeyAlgorithm(int code) {
        _code = code;
    }

    public static NKeyAlgorithm resolve(String name) throws EException {
        NKeyAlgorithm f = valueOf(NKeyAlgorithm.class, name);
        if (f == null) throw new EException("not a valid Key Algorithm string " + name);
        return f;
    }

    public static NKeyAlgorithm resolve(int code) throws EException {
        switch (code) {
            case 1:
                return MD5;
            case 2:
                return Hash;
        }
        throw new EException("not a valid Key Algorithm code " + code);

    }

    public int getCode() {
        return _code;
    }
}
