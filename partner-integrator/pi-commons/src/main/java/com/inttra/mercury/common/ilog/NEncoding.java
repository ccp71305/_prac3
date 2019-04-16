package com.inttra.mercury.common.ilog;

import com.inttra.mercury.common.exception.EException;

public enum NEncoding {
    NA(1, null),
    /**
     * this is Western European
     */
    ISO_8859_1(2, CCharset.CHARSET_ISO_8859_1);
    //ISO_8859_5(3,CCharset.CHARSET_ISO_8859_5),
    //US_ASCII(4,CCharset.CHARSET_US_ASCII);
    int _code = 0;
    CCharset _charset = null;

    NEncoding(int code, CCharset cs) {
        _code = code;
        _charset = cs;
    }

    public static NEncoding getDefault() {
        return ISO_8859_1;
    }

    public static NEncoding resolve(String name) throws EException {
        NEncoding f = valueOf(NEncoding.class, name);
        if (f == null) throw new EException("not a valid Encoding string " + name);
        return f;
    }

    public static NEncoding resolve(Integer code) {
        if (code == null)
            throw new NullPointerException("Encoding code is null");
        switch (code) {
            case 1:
                return NA;
            case 2:
                return ISO_8859_1;
            //case 3: return ISO_8859_5;
            //case 4: return US_ASCII;
        }
        throw new RuntimeException("not a valid Encoding code " + code);
    }


    public int getCode() {
        return _code;
    }

    public CCharset getCharset() {
        return _charset;
    }

}
