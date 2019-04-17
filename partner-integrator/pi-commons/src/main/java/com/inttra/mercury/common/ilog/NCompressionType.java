package com.inttra.mercury.common.ilog;

import com.inttra.mercury.common.exception.EException;

public enum NCompressionType {
    None(0),
    ZIP(1);

    int _code = 0;

    NCompressionType(int code) {
        _code = code;
    }

    public static NCompressionType resolve(String name) throws EException {
        NCompressionType f = valueOf(NCompressionType.class, name);
        if (f == null)
            throw new EException("Compression type '" + name + "' is not valid.");
        return f;
    }

    public static NCompressionType resolve(int code) {
        switch (code) {
            case 0:
                return None;
            case 1:
                return ZIP;
        }
        throw new RuntimeException("Compression type " + code + " is not valid.");
    }

    public int getCode() {
        return _code;
    }
}
