package com.inttra.mercury.networkparticipant.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Hex;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Slf4j
public class CMD5Digest {

    private static String MD5_ALGORITHM = "MD5";
    private static String CHARSET_UTF8 = "UTF-8";

    public static String generateDigest(String s){
        try {
            return new String(Hex.encodeHex(MessageDigest.getInstance(MD5_ALGORITHM).digest(s.getBytes(CHARSET_UTF8))));
        } catch (NoSuchAlgorithmException e) {
            log.error("Unable to get MD5 from hash", e);
            throw new RuntimeException(e);
        } catch (UnsupportedEncodingException e) {
            log.error("Unsupported UTF-8 encoding from string", e);
            throw new RuntimeException(e);
        }
    }

    public static String generateDoubleDigest(String s){
        return generateDigest(generateDigest(s));
    }
}
