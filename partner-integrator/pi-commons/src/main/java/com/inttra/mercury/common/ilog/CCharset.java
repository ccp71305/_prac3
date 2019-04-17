package com.inttra.mercury.common.ilog;

import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.UnsupportedCharsetException;

/**
 * @author Taras Klinchik
 */
public final class CCharset {
    public static CCharset CHARSET_ISO_8859_1 = new CCharset("ISO-8859-1", Charset.forName("ISO-8859-1"));
    public static CCharset CHARSET_ISO_8859_5 = new CCharset("ISO-8859-5", Charset.forName("ISO-8859-5"));
    public static CCharset CHARSET_US_ASCII = new CCharset("US-ASCII", Charset.forName("US-ASCII"));
    private String str = null;
    private Charset chr = null;

    private CCharset(String strEnc, Charset pchr) {
        str = strEnc;
        chr = pchr;
    }

    public static CCharset getCharsetByName(String strEncoding) throws UnsupportedCharsetException {
        try {
            return new CCharset(strEncoding, Charset.forName(strEncoding));
        } catch (IllegalCharsetNameException e) {
            throw new UnsupportedCharsetException(strEncoding);
        }
    }

    public String getCharsetName() {
        return str;
    }

    public Charset getCharset() {
        return chr;
    }

}